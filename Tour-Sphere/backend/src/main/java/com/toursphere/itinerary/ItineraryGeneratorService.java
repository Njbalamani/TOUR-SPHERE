package com.toursphere.itinerary;

import com.toursphere.activity.Activity;
import com.toursphere.activity.ActivityRepository;
import com.toursphere.common.exception.BadRequestException;
import com.toursphere.common.exception.ResourceNotFoundException;
import com.toursphere.destination.Attraction;
import com.toursphere.destination.Destination;
import com.toursphere.destination.DestinationRepository;
import com.toursphere.security.CurrentUser;
import com.toursphere.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Transparent baseline itinerary generator (rule-based, no fabricated ML training claims).
 * Uses real destination/attraction/activity data and the user's inputs to build a day-wise plan.
 */
@Service
public class ItineraryGeneratorService {

    private final ItineraryRepository itineraryRepository;
    private final DestinationRepository destinationRepository;
    private final ActivityRepository activityRepository;
    private final CurrentUser currentUser;
    private final RoutingService routingService;

    public ItineraryGeneratorService(ItineraryRepository itineraryRepository,
                                     DestinationRepository destinationRepository,
                                     ActivityRepository activityRepository,
                                     CurrentUser currentUser,
                                     RoutingService routingService) {
        this.itineraryRepository = itineraryRepository;
        this.destinationRepository = destinationRepository;
        this.activityRepository = activityRepository;
        this.currentUser = currentUser;
        this.routingService = routingService;
    }

    @Transactional
    public ItineraryDtos.GeneratedItineraryResponse generate(ItineraryDtos.GenerateItineraryRequest request) {
        User user = currentUser.require();
        Destination destination = destinationRepository.findById(request.destinationId())
                .orElseThrow(() -> new ResourceNotFoundException("Destination", request.destinationId()));

        LocalDate start = request.startDate() == null ? LocalDate.now().plusDays(1) : request.startDate();
        int days = Math.max(1, Math.min(request.days() == null ? 3 : request.days(), 14));
        int travelers = Math.max(1, request.travelers() == null ? 1 : request.travelers());
        String pace = request.pace() == null ? "balanced" : request.pace().toLowerCase(Locale.ROOT);
        int slotsPerDay = switch (pace) {
            case "relaxed" -> 3;
            case "packed", "fast" -> 5;
            default -> 4;
        };

        Set<String> interestTokens = tokens(request.interests(), request.preferredActivities());
        List<Activity> activities = new ArrayList<>(activityRepository.findByDestinationIdAndActiveTrue(destination.getId()));
        activities.sort(Comparator.comparingDouble((Activity a) -> score(a.getCategory() + " " + a.getName() + " " + a.getDescription(), interestTokens)).reversed());

        List<Attraction> attractions = new ArrayList<>(destination.getAttractions());

        Itinerary itinerary = Itinerary.builder()
                .user(user)
                .title((request.title() == null || request.title().isBlank())
                        ? destination.getName() + " " + days + "-Day Plan" : request.title().trim())
                .destination(destination)
                .startDate(start)
                .endDate(start.plusDays(days - 1L))
                .notes("Generated baseline plan (rule-based). Review and edit before booking.")
                .status(ItineraryStatus.PLANNED)
                .build();
        itineraryRepository.save(itinerary);

        BigDecimal totalBudget = BigDecimal.ZERO;
        double totalDistance = 0.0;
        boolean approximate = false;
        Double prevLat = null; Double prevLng = null;
        int aIdx = 0; int atIdx = 0;
        List<String> explanations = new ArrayList<>();
        explanations.add("Built from real destination data: " + activities.size() + " active activities and " + attractions.size() + " attractions considered.");
        if (!interestTokens.isEmpty()) explanations.add("Prioritized items matching interests: " + String.join(", ", interestTokens));

        for (int day = 1; day <= days; day++) {
            LocalTime time = LocalTime.of(9, 0);
            // morning attraction / highlight
            if (atIdx < attractions.size() || !activities.isEmpty()) {
                if (atIdx < attractions.size() && (day % 2 == 1 || aIdx >= activities.size())) {
                    Attraction at = attractions.get(atIdx++);
                    double[] coords = resolveCoords(at.getLatitude(), at.getLongitude(), destination);
                    ItineraryItem item = buildItem(itinerary, day, time, time.plusHours(2),
                            ItineraryItemType.DESTINATION, at.getId(), at.getName(),
                            "Visit attraction" + (at.getCategory() != null ? " (" + at.getCategory() + ")" : ""),
                            coords[0], coords[1], at.getEntryFee(), itinerary.getItems().size());
                    itinerary.addItem(item);
                    RouteAcc acc = acc(prevLat, prevLng, item); totalDistance += acc.distance; approximate = approximate || acc.approximate; prevLat = item.getLatitude(); prevLng = item.getLongitude();
                    totalBudget = totalBudget.add(nz(item.getEstimatedCost()));
                    time = time.plusHours(3);
                }
            }
            // activities
            int added = 0;
            while (added < Math.max(1, slotsPerDay - 1) && aIdx < activities.size()) {
                Activity act = activities.get(aIdx++);
                if (!interestTokens.isEmpty() && score(act.getCategory() + " " + act.getName(), interestTokens) == 0 && added >= 1 && hasInterestMatchLeft(activities, aIdx, interestTokens)) {
                    continue;
                }
                double[] coords = resolveCoords(act.getLatitude(), act.getLongitude(), destination);
                int durHours = act.getDurationMinutes() == null ? 2 : Math.max(1, Math.min(4, (int) Math.ceil(act.getDurationMinutes() / 60.0)));
                ItineraryItem item = buildItem(itinerary, day, time, time.plusHours(durHours),
                        ItineraryItemType.ACTIVITY, act.getId(), act.getName(),
                        act.getCategory() != null ? "Category: " + act.getCategory() : "Activity",
                        coords[0], coords[1], act.getPriceAmount(), itinerary.getItems().size());
                itinerary.addItem(item);
                RouteAcc acc = acc(prevLat, prevLng, item); totalDistance += acc.distance; approximate = approximate || acc.approximate; prevLat = item.getLatitude(); prevLng = item.getLongitude();
                totalBudget = totalBudget.add(nz(item.getEstimatedCost()));
                time = time.plusHours(durHours + 1);
                added++;
                if (time.isAfter(LocalTime.of(20, 0))) break;
            }
            // fallback if no activities/attractions
            if (added == 0 && atIdx == 0 && activities.isEmpty() && attractions.isEmpty()) {
                double[] coords = resolveCoords(destination.getLatitude(), destination.getLongitude(), destination);
                ItineraryItem item = buildItem(itinerary, day, LocalTime.of(10, 0), LocalTime.of(13, 0),
                        ItineraryItemType.DESTINATION, destination.getId(), "Explore " + destination.getName(),
                        "Free exploration day (no structured activities listed).", coords[0], coords[1], BigDecimal.ZERO, itinerary.getItems().size());
                itinerary.addItem(item);
                totalBudget = totalBudget.add(BigDecimal.ZERO);
            }
        }

        // scale by travelers as estimate note (budget stored as total estimate for group)
        if (travelers > 1) {
            // keep per-activity prices as listed but record travelers in notes
            itinerary.setNotes(itinerary.getNotes() + " Travelers: " + travelers + ". Budget shown as estimated activity/entry total (not a quote).");
        }
        if (request.budget() != null && totalBudget.compareTo(request.budget()) > 0) {
            explanations.add("Estimated activity/entry cost (" + totalBudget.setScale(2, RoundingMode.HALF_UP) + ") exceeds stated budget (" + request.budget() + "); consider removing items.");
        } else if (request.budget() != null) {
            explanations.add("Estimated activity/entry cost stays within stated budget (" + request.budget() + ").");
        }
        itinerary.setTotalBudget(totalBudget.setScale(2, RoundingMode.HALF_UP));
        itinerary.setEstimatedDistanceKm(com.toursphere.common.GeoUtils.round(totalDistance, 2));
        itinerary.setDistanceApproximate(approximate || totalDistance == 0.0);

        return new ItineraryDtos.GeneratedItineraryResponse(toSummary(itinerary), itinerary.getId(), explanations);
    }

    private RouteAcc acc(Double prevLat, Double prevLng, ItineraryItem item) {
        if (prevLat == null || prevLng == null || item.getLatitude() == null || item.getLongitude() == null) return new RouteAcc(0.0, true);
        RoutingService.RouteResult r = routingService.route(List.of(new double[]{prevLat, prevLng}, new double[]{item.getLatitude(), item.getLongitude()}));
        item.setTravelDistanceKm(r.distanceKm());
        return new RouteAcc(r.distanceKm(), r.approximate());
    }
    private record RouteAcc(double distance, boolean approximate) {}

    private boolean hasInterestMatchLeft(List<Activity> activities, int from, Set<String> interests) {
        for (int i = from; i < activities.size(); i++) {
            if (score(activities.get(i).getCategory() + " " + activities.get(i).getName(), interests) > 0) return true;
        }
        return false;
    }

    private static double[] resolveCoords(Double lat, Double lng, Destination d) {
        if (lat != null && lng != null) return new double[]{lat, lng};
        if (d.getLatitude() != null && d.getLongitude() != null) return new double[]{d.getLatitude(), d.getLongitude()};
        return new double[]{0.0, 0.0};
    }

    private static ItineraryItem buildItem(Itinerary it, int day, LocalTime start, LocalTime end,
                                           ItineraryItemType type, Long refId, String title, String notes,
                                           Double lat, Double lng, BigDecimal cost, int sortOrder) {
        return ItineraryItem.builder()
                .itinerary(it).dayNumber(day).startTime(start).endTime(end)
                .type(type).refId(refId).title(title).notes(notes)
                .latitude(lat == 0.0 ? null : lat).longitude(lng == 0.0 ? null : lng)
                .estimatedCost(cost == null ? BigDecimal.ZERO : cost)
                .travelDistanceKm(0.0).sortOrder(sortOrder).build();
    }

    private static BigDecimal nz(BigDecimal v) { return v == null ? BigDecimal.ZERO : v; }

    private static Set<String> tokens(List<String>... lists) {
        Set<String> out = new LinkedHashSet<>();
        if (lists == null) return out;
        for (List<String> list : lists) {
            if (list == null) continue;
            for (String s : list) {
                if (s == null) continue;
                for (String p : s.toLowerCase(Locale.ROOT).split("[^a-z0-9]+")) {
                    if (p.length() > 2) out.add(p);
                }
            }
        }
        return out;
    }

    private static double score(String haystack, Set<String> interests) {
        if (haystack == null || interests.isEmpty()) return 0;
        String h = haystack.toLowerCase(Locale.ROOT);
        int hits = 0;
        for (String t : interests) if (h.contains(t)) hits++;
        return hits;
    }

    private ItineraryDtos.ItinerarySummary toSummary(Itinerary it) {
        return new ItineraryDtos.ItinerarySummary(
                it.getId(), it.getTitle(),
                it.getDestination() != null ? it.getDestination().getName() : null,
                it.getStartDate(), it.getEndDate(), it.getTotalBudget(),
                it.getEstimatedDistanceKm(), it.isDistanceApproximate(), it.isShared(),
                it.getStatus(), it.getItems().size());
    }
}
