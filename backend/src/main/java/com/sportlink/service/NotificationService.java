package com.sportlink.service;

import com.sportlink.model.Notification;
import com.sportlink.model.User;
import com.sportlink.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public Notification notify(User user, String type, String message) {
        Notification n = Notification.builder()
                .user(user)
                .type(type)
                .message(message)
                .build();
        return notificationRepository.save(n);
    }

    public List<Notification> forUser(User user) {
        return notificationRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public void markRead(Notification notification) {
        notification.setIsRead(true);
        notificationRepository.save(notification);
    }

    public long unreadCount(User user) {
        return notificationRepository.countByUserAndIsReadFalse(user);
    }
}
