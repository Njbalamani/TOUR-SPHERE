package com.toursphere.recommendation;

import jakarta.validation.constraints.Min;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class RecommendationDtos {

    private RecommendationDtos() {
    }

    public record RecommendationRequest(
            List<String> interests,
            List<String> preferredActivities,
            BigDecimal budget,
            @Min(1) Integer durationDays,
            String preferredRegion,
            Long preferredCategoryId,
            @Min(1) Integer limit
    ) {
    }

    public record RecommendationItem(
            Long destinationId,
            String name,
            String slug,
            String region,
            String country,
            String categoryName,
            String bestSeason,
            Double averageRating,
            Double latitude,
            Double longitude,
            String heroImageUrl,
            double score,
            List<String> reasons
    ) {
    }

    public record RecommendationResponse(
            String modelVersion,
            String source,
            Instant generatedAt,
            List<RecommendationItem> items
    ) {
    }

    // Payloads exchanged with the Python recommendation service.
    public record Candidate(
            Long id,
            String name,
            String category,
            String region,
            String country,
            String bestSeason,
            Double averageRating,
            String summary,
            List<String> activityTags,
            Double latitude,
            Double longitude,
            String heroImageUrl,
            String slug
    ) {
    }

    public record UserProfile(
            List<String> interests,
            List<String> activities,
            BigDecimal budget,
            Integer durationDays,
            String region,
            List<Long> savedDestinationIds,
            String season
    ) {
    }

    public record PyRequest(UserProfile user, List<Candidate> destinations, int limit) {
    }

    public record PyItem(Long destinationId, double score, List<String> reasons) {
    }

    public record PyResponse(String modelVersion, String generatedAt, List<PyItem> items) {
    }
}
