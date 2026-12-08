package com.toursphere.dashboard;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class DashboardDtos {

    private DashboardDtos() {
    }

    public record PopularDestination(
            Long id,
            String name,
            String slug,
            String heroImageUrl,
            String region,
            Double averageRating,
            Integer ratingCount
    ) {
    }

    public record BookingTrendPoint(LocalDate date, long count) {
    }

    public record EventBrief(Long id, String name, LocalDate startDate, LocalDate endDate,
                             Integer capacity, Integer bookedCount) {
    }

    public record Overview(
            long totalDestinations,
            long activeBusinesses,
            long totalReservations,
            long confirmedReservations,
            long pendingReservations,
            long totalVisitors,
            long totalReviews,
            long verifiedGuides,
            long availableGuides,
            long publishedEvents,
            long eventParticipation,
            BigDecimal confirmedRevenue,
            List<PopularDestination> popularDestinations,
            List<BookingTrendPoint> bookingTrend,
            List<EventBrief> upcomingEvents
    ) {
    }
}
