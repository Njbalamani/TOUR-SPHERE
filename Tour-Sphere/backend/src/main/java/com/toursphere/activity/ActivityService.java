package com.toursphere.activity;

import com.toursphere.business.TourismBusinessRepository;
import com.toursphere.common.exception.ResourceNotFoundException;
import com.toursphere.destination.DestinationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final DestinationRepository destinationRepository;
    private final TourismBusinessRepository businessRepository;

    public ActivityService(ActivityRepository activityRepository,
                           DestinationRepository destinationRepository,
                           TourismBusinessRepository businessRepository) {
        this.activityRepository = activityRepository;
        this.destinationRepository = destinationRepository;
        this.businessRepository = businessRepository;
    }

    @Transactional(readOnly = true)
    public List<ActivityDtos.ActivityDto> search(Long destinationId, String q) {
        return activityRepository.search(destinationId == null ? -1L : destinationId,
                        q == null ? "" : q.trim())
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ActivityDtos.ActivityDto get(Long id) {
        return toDto(load(id));
    }

    @Transactional
    public ActivityDtos.ActivityDto create(ActivityDtos.CreateActivityRequest request) {
        Activity activity = Activity.builder()
                .destination(request.destinationId() == null ? null
                        : destinationRepository.findById(request.destinationId())
                        .orElseThrow(() -> new ResourceNotFoundException("Destination", request.destinationId())))
                .business(request.businessId() == null ? null
                        : businessRepository.findById(request.businessId())
                        .orElseThrow(() -> new ResourceNotFoundException("TourismBusiness", request.businessId())))
                .name(request.name().trim())
                .description(request.description())
                .category(request.category())
                .durationMinutes(request.durationMinutes())
                .priceAmount(request.priceAmount())
                .currency(request.currency() == null ? "USD" : request.currency())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .difficulty(request.difficulty())
                .imageUrl(request.imageUrl())
                .active(true)
                .build();
        activityRepository.save(activity);
        return toDto(activity);
    }

    @Transactional
    public void deactivate(Long id) {
        Activity activity = load(id);
        activity.setActive(false);
    }

    @Transactional(readOnly = true)
    public long countActive() {
        return activityRepository.countByActiveTrue();
    }

    private Activity load(Long id) {
        return activityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Activity", id));
    }

    private ActivityDtos.ActivityDto toDto(Activity a) {
        return new ActivityDtos.ActivityDto(a.getId(),
                a.getDestination() != null ? a.getDestination().getId() : null,
                a.getDestination() != null ? a.getDestination().getName() : null,
                a.getBusiness() != null ? a.getBusiness().getId() : null,
                a.getName(), a.getDescription(), a.getCategory(), a.getDurationMinutes(),
                a.getPriceAmount(), a.getCurrency(), a.getLatitude(), a.getLongitude(),
                a.getDifficulty(), a.isActive(), a.getImageUrl());
    }
}
