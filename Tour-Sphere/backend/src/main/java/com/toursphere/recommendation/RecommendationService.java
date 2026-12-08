package com.toursphere.recommendation;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.toursphere.activity.Activity;
import com.toursphere.activity.ActivityRepository;
import com.toursphere.common.exception.BadRequestException;
import com.toursphere.destination.Destination;
import com.toursphere.destination.DestinationRepository;
import com.toursphere.itinerary.Itinerary;
import com.toursphere.itinerary.ItineraryRepository;
import com.toursphere.security.CurrentUser;
import com.toursphere.user.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class RecommendationService {

    private static final Logger log = LoggerFactory.getLogger(RecommendationService.class);
    private static final String PY_MODEL_VERSION = "tfidf-cosine-v1";
    private static final String FALLBACK_MODEL_VERSION = "fallback-heuristic-v1";

    private final DestinationRepository destinationRepository;
    private final ActivityRepository activityRepository;
    private final ItineraryRepository itineraryRepository;
    private final RecommendationResultRepository resultRepository;
    private final CurrentUser currentUser;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;
    private final boolean enabled;
    private final String baseUrl;

    public RecommendationService(DestinationRepository destinationRepository,
                                 ActivityRepository activityRepository,
                                 ItineraryRepository itineraryRepository,
                                 RecommendationResultRepository resultRepository,
                                 CurrentUser currentUser,
                                 ObjectMapper objectMapper,
                                 @Value("${toursphere.recommendation.base-url}") String baseUrl,
                                 @Value("${toursphere.recommendation.enabled:true}") boolean enabled,
                                 @Value("${toursphere.recommendation.timeout-seconds:10}") int timeoutSeconds) {
        this.destinationRepository = destinationRepository;
        this.activityRepository = activityRepository;
        this.itineraryRepository = itineraryRepository;
        this.resultRepository = resultRepository;
        this.currentUser = currentUser;
        this.objectMapper = objectMapper;
        this.baseUrl = baseUrl;
        this.enabled = enabled;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(timeoutSeconds * 1000);
        factory.setReadTimeout(timeoutSeconds * 1000);
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    @Transactional
    public RecommendationDtos.RecommendationResponse recommend(RecommendationDtos.RecommendationRequest request) {
        List<String> interests = safeList(request.interests());
        List<String> activities = safeList(request.preferredActivities());
        int limit = request.limit() == null ? 6 : Math.min(Math.max(request.limit(), 1), 24);

        List<Destination> destinations = destinationRepository.findByActiveTrue();
        if (request.preferredCategoryId() != null) {
            destinations = destinations.stream()
                    .filter(d -> d.getCategory() != null
                            && d.getCategory().getId().equals(request.preferredCategoryId()))
                    .toList();
        }
        if (destinations.isEmpty()) {
            throw new BadRequestException("No destinations available for the selected filters");
        }

        List<RecommendationDtos.Candidate> candidates = destinations.stream()
                .map(this::toCandidate).toList();

        List<Long> savedIds = savedDestinationIds();
        RecommendationDtos.UserProfile profile = new RecommendationDtos.UserProfile(
                interests, activities, request.budget(), request.durationDays(),
                request.preferredRegion(), savedIds, currentSeason());

        RecommendationDtos.PyRequest pyRequest = new RecommendationDtos.PyRequest(profile, candidates, limit);

        RecommendationDtos.RecommendationResponse response = null;
        if (enabled) {
            try {
                response = callPython(pyRequest, candidates);
            } catch (Exception ex) {
                log.warn("Recommendation service unavailable, using fallback: {}", ex.getMessage());
            }
        }
        if (response == null) {
            response = fallback(profile, candidates, limit);
        }
        persist(request, response);
        return response;
    }

    @Transactional(readOnly = true)
    public List<RecommendationDtos.RecommendationItem> similar(Long destinationId, int limit) {
        Destination target = destinationRepository.findById(destinationId)
                .orElseThrow(() -> new com.toursphere.common.exception.ResourceNotFoundException("Destination", destinationId));
        Set<String> targetTokens = tokensOf(target.getName(), target.getSummary(), target.getRegion(),
                target.getBestSeason(), categoryName(target));
        List<RecommendationDtos.Candidate> candidates = destinationRepository.findByActiveTrue().stream()
                .filter(d -> !d.getId().equals(destinationId))
                .map(this::toCandidate).toList();
        List<RecommendationDtos.RecommendationItem> items = new ArrayList<>();
        for (RecommendationDtos.Candidate c : candidates) {
            Set<String> tokens = tokensOf(c.name(), c.summary(), c.region(), c.bestSeason(), c.category());
            double score = jaccard(targetTokens, tokens);
            if (score > 0) {
                items.add(toItem(c, score, List.of("Shares traits with " + target.getName())));
            }
        }
        items.sort(Comparator.comparingDouble(RecommendationDtos.RecommendationItem::score).reversed());
        return items.stream().limit(Math.max(limit, 1)).toList();
    }

    private RecommendationDtos.RecommendationResponse callPython(RecommendationDtos.PyRequest pyRequest,
                                                                 List<RecommendationDtos.Candidate> candidates) throws Exception {
        String body = objectMapper.writeValueAsString(pyRequest);
        String responseBody = restClient.post()
                .uri(baseUrl + "/recommend")
                .header("Content-Type", "application/json")
                .body(body)
                .retrieve()
                .body(String.class);
        RecommendationDtos.PyResponse pyResponse = objectMapper.readValue(responseBody,
                RecommendationDtos.PyResponse.class);
        Map<Long, RecommendationDtos.Candidate> byId = new HashMap<>();
        candidates.forEach(c -> byId.put(c.id(), c));
        List<RecommendationDtos.RecommendationItem> items = new ArrayList<>();
        if (pyResponse.items() != null) {
            for (RecommendationDtos.PyItem item : pyResponse.items()) {
                RecommendationDtos.Candidate candidate = byId.get(item.destinationId());
                if (candidate != null) {
                    items.add(toItem(candidate, item.score(),
                            item.reasons() == null ? List.of() : item.reasons()));
                }
            }
        }
        return new RecommendationDtos.RecommendationResponse(
                pyResponse.modelVersion() == null ? PY_MODEL_VERSION : pyResponse.modelVersion(),
                "python", Instant.now(), items);
    }

    private RecommendationDtos.RecommendationResponse fallback(RecommendationDtos.UserProfile profile,
                                                               List<RecommendationDtos.Candidate> candidates,
                                                               int limit) {
        Set<String> interestTokens = tokensOf(profile.interests().toArray(String[]::new));
        interestTokens.addAll(tokensOf(profile.activities().toArray(String[]::new)));
        String season = profile.season();
        String region = profile.region() == null ? "" : profile.region().toLowerCase(Locale.ROOT);

        List<RecommendationDtos.RecommendationItem> items = new ArrayList<>();
        for (RecommendationDtos.Candidate c : candidates) {
            Set<String> candidateTokens = tokensOf(c.category(), c.summary(), c.bestSeason(), c.region(),
                    String.join(" ", c.activityTags()));
            Set<String> matched = new HashSet<>(interestTokens);
            matched.retainAll(candidateTokens);
            double interestScore = interestTokens.isEmpty() ? 0.4
                    : Math.min(1.0, matched.size() / (double) interestTokens.size());
            double ratingScore = c.averageRating() == null ? 0.0 : Math.min(1.0, c.averageRating() / 5.0);
            boolean seasonMatch = c.bestSeason() != null
                    && c.bestSeason().toLowerCase(Locale.ROOT).contains(season);
            boolean regionMatch = !region.isBlank() && c.region() != null
                    && c.region().toLowerCase(Locale.ROOT).contains(region);
            double score = 0.55 * interestScore + 0.2 * ratingScore
                    + (seasonMatch ? 0.15 : 0.0) + (regionMatch ? 0.1 : 0.0);

            List<String> reasons = new ArrayList<>();
            if (!matched.isEmpty()) {
                reasons.add("Matches your interests: " + String.join(", ", matched));
            }
            if (regionMatch) {
                reasons.add("Located in your preferred region (" + c.region() + ")");
            }
            if (seasonMatch) {
                reasons.add("In season during " + season);
            }
            if (ratingScore >= 0.8 && c.averageRating() != null) {
                reasons.add("Highly rated by visitors (" + c.averageRating() + "/5)");
            }
            if (reasons.isEmpty()) {
                reasons.add("Recommended based on overall popularity and destination quality");
            }
            items.add(toItem(c, Math.round(score * 1000.0) / 1000.0, reasons));
        }
        items.sort(Comparator.comparingDouble(RecommendationDtos.RecommendationItem::score).reversed());
        return new RecommendationDtos.RecommendationResponse(FALLBACK_MODEL_VERSION, "fallback",
                Instant.now(), items.stream().limit(limit).toList());
    }

    private void persist(RecommendationDtos.RecommendationRequest request,
                         RecommendationDtos.RecommendationResponse response) {
        try {
            User user = currentUser.optional().orElse(null);
            RecommendationResult entity = RecommendationResult.builder()
                    .user(user)
                    .requestJson(objectMapper.writeValueAsString(request))
                    .resultJson(objectMapper.writeValueAsString(response))
                    .modelVersion(response.modelVersion())
                    .source(response.source())
                    .build();
            resultRepository.save(entity);
        } catch (Exception ex) {
            log.warn("Failed to persist recommendation result: {}", ex.getMessage());
        }
    }

    private RecommendationDtos.Candidate toCandidate(Destination d) {
        List<String> activityTags = activityRepository
                .findByDestinationIdAndActiveTrue(d.getId()).stream()
                .map(Activity::getCategory)
                .filter(c -> c != null && !c.isBlank())
                .distinct().toList();
        return new RecommendationDtos.Candidate(
                d.getId(), d.getName(), categoryName(d), d.getRegion(), d.getCountry(),
                d.getBestSeason(), d.getAverageRating(), d.getSummary(), activityTags,
                d.getLatitude(), d.getLongitude(), d.getHeroImageUrl(), d.getSlug());
    }

    private RecommendationDtos.RecommendationItem toItem(RecommendationDtos.Candidate c, double score,
                                                         List<String> reasons) {
        return new RecommendationDtos.RecommendationItem(
                c.id(), c.name(), c.slug(), c.region(), c.country(), c.category(), c.bestSeason(),
                c.averageRating(), c.latitude(), c.longitude(), c.heroImageUrl(),
                Math.round(score * 1000.0) / 1000.0, reasons);
    }

    private String categoryName(Destination d) {
        return d.getCategory() != null ? d.getCategory().getName() : "";
    }

    private List<Long> savedDestinationIds() {
        return currentUser.optional().map(user -> itineraryRepository
                        .findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                        .map(Itinerary::getDestination)
                        .filter(d -> d != null)
                        .map(Destination::getId)
                        .distinct().toList())
                .orElse(List.of());
    }

    private String currentSeason() {
        int month = LocalDate.now().getMonthValue();
        if (month == 12 || month <= 2) {
            return "winter";
        }
        if (month <= 5) {
            return "spring";
        }
        if (month <= 8) {
            return "summer";
        }
        return "autumn";
    }

    private static List<String> safeList(List<String> input) {
        return input == null ? List.of() : input.stream().filter(s -> s != null && !s.isBlank()).toList();
    }

    private static Set<String> tokensOf(String... values) {
        Set<String> tokens = new LinkedHashSet<>();
        for (String value : values) {
            if (value == null) {
                continue;
            }
            Arrays.stream(value.toLowerCase(Locale.ROOT).split("[^a-z0-9]+"))
                    .filter(t -> t.length() > 2)
                    .forEach(tokens::add);
        }
        return tokens;
    }

    private static double jaccard(Set<String> a, Set<String> b) {
        if (a.isEmpty() || b.isEmpty()) {
            return 0.0;
        }
        Set<String> intersection = new HashSet<>(a);
        intersection.retainAll(b);
        Set<String> union = new HashSet<>(a);
        union.addAll(b);
        return intersection.size() / (double) union.size();
    }
}
