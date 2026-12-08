package com.toursphere.review;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public final class ReviewDtos {

    private ReviewDtos() {
    }

    public record ReviewDto(
            Long id,
            ReviewTargetType targetType,
            Long targetId,
            Integer rating,
            String title,
            String comment,
            String reviewerName,
            Instant createdAt
    ) {
    }

    public record CreateReviewRequest(
            @NotNull ReviewTargetType targetType,
            @NotNull Long targetId,
            @NotNull @Min(1) @Max(5) Integer rating,
            String title,
            @NotBlank String comment
    ) {
    }

    public record RatingSummary(Double averageRating, long count) {
    }
}
