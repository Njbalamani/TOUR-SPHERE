package com.toursphere.notification;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Notifications", description = "User notifications")
@RestController
@RequestMapping("/api/notifications")
@PreAuthorize("isAuthenticated()")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Operation(summary = "List the current user's notifications")
    @GetMapping
    public List<NotificationDtos.NotificationDto> mine() {
        return notificationService.listMine();
    }

    @Operation(summary = "Count unread notifications")
    @GetMapping("/unread-count")
    public UnreadCount unread() {
        return new UnreadCount(notificationService.unreadCount());
    }

    @Operation(summary = "Mark a notification as read")
    @PutMapping("/{id}/read")
    public NotificationDtos.NotificationDto markRead(@PathVariable Long id) {
        return notificationService.markRead(id);
    }

    @Operation(summary = "Mark all notifications as read")
    @PutMapping("/read-all")
    public UnreadCount markAllRead() {
        notificationService.markAllRead();
        return new UnreadCount(0);
    }

    public record UnreadCount(long count) {
    }
}
