package com.toursphere.notification;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public final class NotificationDtos {

    private NotificationDtos() {
    }

    public record NotificationDto(
            Long id,
            String title,
            String message,
            NotificationType type,
            boolean read,
            Instant createdAt
    ) {
    }

    public record CreateNotificationRequest(
            @NotNull Long userId,
            @NotBlank String title,
            @NotBlank String message,
            @NotNull NotificationType type
    ) {
    }
}
