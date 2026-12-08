package com.toursphere.dashboard;

import com.toursphere.business.TourismBusinessRepository;
import com.toursphere.destination.DestinationRepository;
import com.toursphere.event.TourismEventRepository;
import com.toursphere.guide.GuideRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Public", description = "Public, non-authenticated statistics")
@RestController
@RequestMapping("/api/public")
public class PublicController {

    private final DestinationRepository destinationRepository;
    private final TourismBusinessRepository businessRepository;
    private final TourismEventRepository eventRepository;
    private final GuideRepository guideRepository;

    public PublicController(DestinationRepository destinationRepository,
                            TourismBusinessRepository businessRepository,
                            TourismEventRepository eventRepository,
                            GuideRepository guideRepository) {
        this.destinationRepository = destinationRepository;
        this.businessRepository = businessRepository;
        this.eventRepository = eventRepository;
        this.guideRepository = guideRepository;
    }

    @Operation(summary = "Public platform statistics")
    @GetMapping("/overview")
    public PublicOverview overview() {
        return new PublicOverview(
                destinationRepository.countByActiveTrue(),
                businessRepository.countByActiveTrue(),
                eventRepository.countByStatus(com.toursphere.event.EventStatus.PUBLISHED),
                guideRepository.countByVerificationStatus(com.toursphere.business.VerificationStatus.VERIFIED)
        );
    }

    public record PublicOverview(long destinations, long businesses, long events, long guides) {
    }
}
