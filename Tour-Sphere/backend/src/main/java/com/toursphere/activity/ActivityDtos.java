package com.toursphere.activity;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public final class ActivityDtos {

    private ActivityDtos() {
    }

    public record ActivityDto(
            Long id,
            Long destinationId,
            String destinationName,
            Long businessId,
            String name,
            String description,
            String category,
            Integer durationMinutes,
            BigDecimal priceAmount,
            String currency,
            Double latitude,
            Double longitude,
            String difficulty,
            boolean active,
            String imageUrl
    ) {
    }

    public record CreateActivityRequest(
            Long destinationId,
            Long businessId,
            @NotBlank String name,
            String description,
            String category,
            Integer durationMinutes,
            BigDecimal priceAmount,
            String currency,
            Double latitude,
            Double longitude,
            String difficulty,
            String imageUrl
    ) {
    }
}
