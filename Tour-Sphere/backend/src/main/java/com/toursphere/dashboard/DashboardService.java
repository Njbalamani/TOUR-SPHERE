package com.toursphere.dashboard;

import com.toursphere.analytics.AnalyticsService;
import com.toursphere.booking.BookingService;
import com.toursphere.booking.Reservation;
import com.toursphere.booking.ReservationRepository;
import com.toursphere.booking.ReservationStatus;
import com.toursphere.business.TourismBusiness;
import com.toursphere.business.TourismBusinessRepository;
import com.toursphere.destination.Destination;
import com.toursphere.destination.DestinationRepository;
import com.toursphere.event.TourismEvent;
import com.toursphere.event.TourismEventRepository;
import com.toursphere.guide.GuideRepository;
import com.toursphere.review.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final DestinationRepository destinationRepository;
    private final TourismBusinessRepository businessRepository;
    private final ReservationRepository reservationRepository;
    private final GuideRepository guideRepository;
    private final TourismEventRepository eventRepository;
    private final ReviewRepository reviewRepository;
    private final AnalyticsService analyticsService;
    private final BookingService bookingService;

    public DashboardService(DestinationRepository destinationRepository,
                            TourismBusinessRepository businessRepository,
                            ReservationRepository reservationRepository,
                            GuideRepository guideRepository,
                            TourismEventRepository eventRepository,
                            ReviewRepository reviewRepository,
                            AnalyticsService analyticsService,
                            BookingService bookingService) {
        this.destinationRepository = destinationRepository;
        this.businessRepository = businessRepository;
        this.reservationRepository = reservationRepository;
        this.guideRepository = guideRepository;
        this.eventRepository = eventRepository;
        this.reviewRepository = reviewRepository;
        this.analyticsService = analyticsService;
        this.bookingService = bookingService;
    }

    @Transactional(readOnly = true)
    public DashboardDtos.Overview overview() {
        List<Destination> activeDestinations = destinationRepository.findByActiveTrue();
        List<Destination> popular = activeDestinations.stream()
                .sorted(Comparator.comparing((Destination d) ->
                        d.getRatingCount() == null ? 0 : d.getRatingCount()).reversed())
                .limit(5)
                .toList();

        List<TourismEvent> publishedEvents = eventRepository.findByStatusOrderByStartDateAsc(
                com.toursphere.event.EventStatus.PUBLISHED);
        int eventParticipation = publishedEvents.stream()
                .mapToInt(e -> e.getBookedCount() == null ? 0 : e.getBookedCount()).sum();

        long verifiedGuides = guideRepository.countByVerificationStatus(
                com.toursphere.business.VerificationStatus.VERIFIED);
        long availableGuides = guideRepository.search(-1L, "").size();

        return new DashboardDtos.Overview(
                activeDestinations.size(),
                businessRepository.countByActiveTrue(),
                reservationRepository.count(),
                reservationRepository.countByStatus(ReservationStatus.CONFIRMED),
                reservationRepository.countByStatus(ReservationStatus.PENDING),
                analyticsService.totalVisitors(),
                reviewRepository.count(),
                verifiedGuides,
                availableGuides,
                publishedEvents.size(),
                eventParticipation,
                bookingService.confirmedRevenue(),
                popular.stream().map(this::toPopular).toList(),
                bookingTrend(14),
                publishedEvents.stream().limit(5).map(this::toEventBrief).toList()
        );
    }

    @Transactional(readOnly = true)
    public List<DashboardDtos.BookingTrendPoint> bookingTrend(int days) {
        Instant since = LocalDate.now().minusDays(days - 1L).atStartOfDay().toInstant(ZoneOffset.UTC);
        List<Reservation> reservations = reservationRepository.findByCreatedAtAfter(since);
        Map<LocalDate, Long> counts = new LinkedHashMap<>();
        for (int i = days - 1; i >= 0; i--) {
            counts.put(LocalDate.now().minusDays(i), 0L);
        }
        for (Reservation r : reservations) {
            if (r.getCreatedAt() == null) {
                continue;
            }
            LocalDate date = r.getCreatedAt().atZone(ZoneOffset.UTC).toLocalDate();
            counts.computeIfPresent(date, (k, v) -> v + 1);
        }
        List<DashboardDtos.BookingTrendPoint> trend = new ArrayList<>();
        counts.forEach((date, count) -> trend.add(new DashboardDtos.BookingTrendPoint(date, count)));
        return trend;
    }

    private DashboardDtos.PopularDestination toPopular(Destination d) {
        return new DashboardDtos.PopularDestination(d.getId(), d.getName(), d.getSlug(),
                d.getHeroImageUrl(), d.getRegion(), d.getAverageRating(), d.getRatingCount());
    }

    private DashboardDtos.EventBrief toEventBrief(TourismEvent e) {
        return new DashboardDtos.EventBrief(e.getId(), e.getName(), e.getStartDate(), e.getEndDate(),
                e.getCapacity(), e.getBookedCount());
    }

    public record MoneyDto(BigDecimal amount, String currency) {
    }
}
