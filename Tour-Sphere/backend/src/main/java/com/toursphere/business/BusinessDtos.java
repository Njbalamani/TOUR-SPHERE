package com.toursphere.business;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class BusinessDtos {

    private BusinessDtos() {
    }

    public record ServiceDto(
            Long id,
            String name,
            String description,
            String category,
            BigDecimal priceAmount,
            String currency,
            Integer durationMinutes,
            Integer capacity,
            boolean available,
            Double latitude,
            Double longitude,
            String imageUrl
    ) {
    }

    public record AccommodationDto(
            Long id,
            String name,
            String roomType,
            Integer maxGuests,
            BigDecimal pricePerNight,
            String currency,
            Integer totalRooms,
            String amenities,
            boolean available
    ) {
    }

    public record BusinessSummary(
            Long id,
            String name,
            BusinessType type,
            String description,
            String address,
            String region,
            Double latitude,
            Double longitude,
            String heroImageUrl,
            VerificationStatus verificationStatus,
            Double averageRating,
            Integer ratingCount,
            boolean active
    ) {
    }

    public record BusinessDetail(
            Long id,
            String name,
            BusinessType type,
            String description,
            String email,
            String phone,
            String website,
            String address,
            String region,
            Double latitude,
            Double longitude,
            Long destinationId,
            String destinationName,
            String heroImageUrl,
            VerificationStatus verificationStatus,
            Instant verifiedAt,
            Double averageRating,
            Integer ratingCount,
            boolean active,
            List<ServiceDto> services,
            List<AccommodationDto> accommodations
    ) {
    }

    public record CreateBusinessRequest(
            @NotBlank String name,
            @NotNull BusinessType type,
            String description,
            @Email String email,
            String phone,
            String website,
            String address,
            Double latitude,
            Double longitude,
            Long destinationId,
            String heroImageUrl
    ) {
    }

    public record CreateServiceRequest(
            @NotBlank String name,
            String description,
            String category,
            BigDecimal priceAmount,
            String currency,
            Integer durationMinutes,
            Integer capacity,
            Boolean available,
            Double latitude,
            Double longitude,
            String imageUrl
    ) {
    }

    public record CreateAccommodationRequest(
            @NotBlank String name,
            String roomType,
            Integer maxGuests,
            BigDecimal pricePerNight,
            String currency,
            Integer totalRooms,
            String amenities,
            Boolean available
    ) {
    }

    public record VerificationRequest(@NotNull VerificationStatus status) {
    }
}
