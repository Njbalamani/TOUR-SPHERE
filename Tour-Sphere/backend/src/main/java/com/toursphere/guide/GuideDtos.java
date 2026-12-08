package com.toursphere.guide;

import com.toursphere.business.VerificationStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public final class GuideDtos {

    private GuideDtos() {
    }

    public record AvailabilityDto(
            Long id,
            LocalDate availableDate,
            LocalTime startTime,
            LocalTime endTime,
            boolean available,
            String note
    ) {
    }

    public record GuideSummary(
            Long id,
            Long userId,
            String displayName,
            String bio,
            List<String> languages,
            List<String> specializations,
            BigDecimal hourlyRate,
            String currency,
            Integer yearsExperience,
            Long destinationId,
            String destinationName,
            VerificationStatus verificationStatus,
            boolean available,
            Double averageRating,
            Integer ratingCount,
            String photoUrl
    ) {
    }

    public record GuideDetail(
            GuideSummary summary,
            List<AvailabilityDto> availability
    ) {
    }

    public record RegisterGuideRequest(
            @NotBlank String displayName,
            String bio,
            List<String> languages,
            List<String> specializations,
            @DecimalMin("0.0") BigDecimal hourlyRate,
            String currency,
            Integer yearsExperience,
            Long destinationId,
            String photoUrl
    ) {
    }

    public record AvailabilityRequest(
            @NotNull LocalDate availableDate,
            LocalTime startTime,
            LocalTime endTime,
            Boolean available,
            String note
    ) {
    }

    public record GuidePerformance(
            Long guideId,
            String displayName,
            long totalAssignments,
            long completedAssignments,
            long cancelledAssignments,
            Double averageRating,
            Integer ratingCount
    ) {
    }
}
