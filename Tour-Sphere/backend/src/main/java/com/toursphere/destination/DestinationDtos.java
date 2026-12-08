package com.toursphere.destination;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public final class DestinationDtos {

    private DestinationDtos() {
    }

    public record CategoryDto(Long id, String name, String slug, String description, String icon) {
        public static CategoryDto from(DestinationCategory c) {
            return new CategoryDto(c.getId(), c.getName(), c.getSlug(), c.getDescription(), c.getIcon());
        }
    }

    public record ImageDto(Long id, String url, String caption, Integer sortOrder) {
    }

    public record FacilityDto(Long id, String name, String type, String description, boolean wheelchairAccessible) {
    }

    public record AttractionDto(Long id, String name, String description, String category,
                                Double latitude, Double longitude, BigDecimal entryFee,
                                String openingHours, boolean familyFriendly) {
    }

    public record DestinationSummary(
            Long id,
            String name,
            String slug,
            String summary,
            String region,
            String country,
            Double latitude,
            Double longitude,
            String heroImageUrl,
            String categoryName,
            String bestSeason,
            Double averageRating,
            Integer ratingCount,
            boolean featured,
            boolean sampleData,
            Double distanceKm
    ) {
    }

    public record DestinationDetail(
            Long id,
            String name,
            String slug,
            String summary,
            String description,
            String history,
            Double latitude,
            Double longitude,
            String address,
            String region,
            String country,
            CategoryDto category,
            String heroImageUrl,
            String operatingHours,
            String accessibilityInfo,
            String seasonalInfo,
            String bestSeason,
            boolean active,
            boolean featured,
            boolean sampleData,
            Double averageRating,
            Integer ratingCount,
            List<ImageDto> images,
            List<FacilityDto> facilities,
            List<AttractionDto> attractions
    ) {
    }

    public record CreateDestinationRequest(
            @NotBlank @Size(max = 160) String name,
            @NotBlank @Size(max = 600) String summary,
            String description,
            String history,
            @NotNull @DecimalMin("-90.0") @DecimalMax("90.0") Double latitude,
            @NotNull @DecimalMin("-180.0") @DecimalMax("180.0") Double longitude,
            String address,
            String region,
            String country,
            Long categoryId,
            String heroImageUrl,
            String operatingHours,
            String accessibilityInfo,
            String seasonalInfo,
            String bestSeason,
            Boolean featured
    ) {
    }

    public record NearbyResult(DestinationSummary destination, double distanceKm) {
    }
}
