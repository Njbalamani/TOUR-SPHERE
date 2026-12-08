package com.toursphere.notification;

import com.toursphere.common.exception.ResourceNotFoundException;
import com.toursphere.security.CurrentUser;
import com.toursphere.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final CurrentUser currentUser;

    public NotificationService(NotificationRepository notificationRepository, CurrentUser currentUser) {
        this.notificationRepository = notificationRepository;
        this.currentUser = currentUser;
    }

    @Transactional
    public void notifyUser(User user, String title, String message, NotificationType type) {
        if (user == null) {
            return;
        }
        notificationRepository.save(Notification.builder()
                .user(user)
                .title(title)
                .message(message)
                .type(type)
                .read(false)
                .build());
    }

    @Transactional(readOnly = true)
    public List<NotificationDtos.NotificationDto> listMine() {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(currentUser.id())
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public long unreadCount() {
        return notificationRepository.countByUserIdAndReadFalse(currentUser.id());
    }

    @Transactional
    public NotificationDtos.NotificationDto markRead(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", id));
        if (!notification.getUser().getId().equals(currentUser.id())) {
            throw new ResourceNotFoundException("Notification", id);
        }
        notification.setRead(true);
        return toDto(notification);
    }

    @Transactional
    public int markAllRead() {
        return notificationRepository.markAllRead(currentUser.id());
    }

    private NotificationDtos.NotificationDto toDto(Notification n) {
        return new NotificationDtos.NotificationDto(n.getId(), n.getTitle(), n.getMessage(),
                n.getType(), n.isRead(), n.getCreatedAt() == null ? Instant.now() : n.getCreatedAt());
    }
}
