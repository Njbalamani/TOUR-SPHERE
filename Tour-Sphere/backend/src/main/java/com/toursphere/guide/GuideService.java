package com.toursphere.guide;

import com.toursphere.business.VerificationStatus;
import com.toursphere.common.exception.ConflictException;
import com.toursphere.common.exception.ForbiddenOperationException;
import com.toursphere.common.exception.ResourceNotFoundException;
import com.toursphere.destination.DestinationRepository;
import com.toursphere.security.CurrentUser;
import com.toursphere.user.Role;
import com.toursphere.user.User;
import com.toursphere.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

@Service
public class GuideService {

    private final GuideRepository guideRepository;
    private final GuideAvailabilityRepository availabilityRepository;
    private final DestinationRepository destinationRepository;
    private final UserRepository userRepository;
    private final CurrentUser currentUser;

    public GuideService(GuideRepository guideRepository,
                        GuideAvailabilityRepository availabilityRepository,
                        DestinationRepository destinationRepository,
                        UserRepository userRepository,
                        CurrentUser currentUser) {
        this.guideRepository = guideRepository;
        this.availabilityRepository = availabilityRepository;
        this.destinationRepository = destinationRepository;
        this.userRepository = userRepository;
        this.currentUser = currentUser;
    }

    @Transactional
    public GuideDtos.GuideSummary register(GuideDtos.RegisterGuideRequest request) {
        User user = currentUser.require();
        if (guideRepository.existsByUserId(user.getId())) {
            throw new ConflictException("A guide profile already exists for this account");
        }
        Guide guide = Guide.builder()
                .user(user)
                .displayName(request.displayName().trim())
                .bio(request.bio())
                .languages(join(request.languages()))
                .specializations(join(request.specializations()))
                .hourlyRate(request.hourlyRate())
                .currency(request.currency() == null ? "USD" : request.currency())
                .yearsExperience(request.yearsExperience())
                .destination(request.destinationId() == null ? null
                        : destinationRepository.findById(request.destinationId())
                        .orElseThrow(() -> new ResourceNotFoundException("Destination", request.destinationId())))
                .photoUrl(request.photoUrl())
                .verificationStatus(VerificationStatus.PENDING)
                .available(true)
                .build();
        guideRepository.save(guide);
        if (!user.getRoles().contains(Role.GUIDE)) {
            user.getRoles().add(Role.GUIDE);
            userRepository.save(user);
        }
        return toSummary(guide);
    }

    @Transactional
    public GuideDtos.GuideSummary update(Long id, GuideDtos.RegisterGuideRequest request) {
        Guide guide = load(id);
        assertOwnerOrAdmin(guide);
        guide.setDisplayName(request.displayName().trim());
        guide.setBio(request.bio());
        guide.setLanguages(join(request.languages()));
        guide.setSpecializations(join(request.specializations()));
        guide.setHourlyRate(request.hourlyRate());
        if (request.currency() != null) {
            guide.setCurrency(request.currency());
        }
        guide.setYearsExperience(request.yearsExperience());
        guide.setPhotoUrl(request.photoUrl());
        if (request.destinationId() != null) {
            guide.setDestination(destinationRepository.findById(request.destinationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Destination", request.destinationId())));
        }
        return toSummary(guide);
    }

    @Transactional(readOnly = true)
    public List<GuideDtos.GuideSummary> search(Long destinationId, String q) {
        return guideRepository.search(destinationId == null ? -1L : destinationId,
                        q == null ? "" : q.trim())
                .stream().map(this::toSummary).toList();
    }

    @Transactional(readOnly = true)
    public GuideDtos.GuideDetail get(Long id) {
        Guide guide = load(id);
        List<GuideDtos.AvailabilityDto> availability = guide.getUser() == null ? List.of()
                : availabilityRepository.findByGuideIdOrderByAvailableDateAsc(id).stream()
                .map(this::toAvailability).toList();
        return new GuideDtos.GuideDetail(toSummary(guide), availability);
    }

    @Transactional(readOnly = true)
    public List<GuideDtos.GuideSummary> mine() {
        return guideRepository.findByUserId(currentUser.id())
                .map(g -> List.of(toSummary(g))).orElse(List.of());
    }

    @Transactional
    public GuideDtos.AvailabilityDto addAvailability(Long guideId, GuideDtos.AvailabilityRequest request) {
        Guide guide = load(guideId);
        assertOwnerOrAdmin(guide);
        GuideAvailability availability = GuideAvailability.builder()
                .guide(guide)
                .availableDate(request.availableDate())
                .startTime(request.startTime())
                .endTime(request.endTime())
                .available(request.available() == null || request.available())
                .note(request.note())
                .build();
        availabilityRepository.save(availability);
        return toAvailability(availability);
    }

    @Transactional(readOnly = true)
    public List<GuideDtos.AvailabilityDto> availability(Long guideId, LocalDate from, LocalDate to) {
        List<GuideAvailability> result = (from != null && to != null)
                ? availabilityRepository.findByGuideIdAndAvailableDateBetween(guideId, from, to)
                : availabilityRepository.findByGuideIdOrderByAvailableDateAsc(guideId);
        return result.stream()
                .sorted(Comparator.comparing(GuideAvailability::getAvailableDate))
                .map(this::toAvailability).toList();
    }

    @Transactional
    public GuideDtos.GuideSummary verify(Long id, VerificationStatus status) {
        Guide guide = load(id);
        guide.setVerificationStatus(status);
        if (status != VerificationStatus.VERIFIED) {
            guide.setAvailable(false);
        } else {
            guide.setAvailable(true);
        }
        return toSummary(guide);
    }

    @Transactional(readOnly = true)
    public long countVerified() {
        return guideRepository.countByVerificationStatus(VerificationStatus.VERIFIED);
    }

    private Guide load(Long id) {
        return guideRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Guide", id));
    }

    private void assertOwnerOrAdmin(Guide guide) {
        User user = currentUser.require();
        boolean admin = user.getRoles().contains(Role.ADMIN)
                || user.getRoles().contains(Role.TOURISM_AUTHORITY);
        boolean owner = guide.getUser() != null && guide.getUser().getId().equals(user.getId());
        if (!admin && !owner) {
            throw new ForbiddenOperationException("You do not have permission to modify this guide");
        }
    }

    private GuideDtos.GuideSummary toSummary(Guide g) {
        return new GuideDtos.GuideSummary(
                g.getId(), g.getUser() != null ? g.getUser().getId() : null,
                g.getDisplayName(), g.getBio(), split(g.getLanguages()), split(g.getSpecializations()),
                g.getHourlyRate(), g.getCurrency(), g.getYearsExperience(),
                g.getDestination() != null ? g.getDestination().getId() : null,
                g.getDestination() != null ? g.getDestination().getName() : null,
                g.getVerificationStatus(), g.isAvailable(), g.getAverageRating(), g.getRatingCount(),
                g.getPhotoUrl());
    }

    private GuideDtos.AvailabilityDto toAvailability(GuideAvailability a) {
        return new GuideDtos.AvailabilityDto(a.getId(), a.getAvailableDate(), a.getStartTime(),
                a.getEndTime(), a.isAvailable(), a.getNote());
    }

    private static String join(List<String> values) {
        return values == null || values.isEmpty() ? null : String.join(",", values);
    }

    private static List<String> split(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.stream(value.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }
}
