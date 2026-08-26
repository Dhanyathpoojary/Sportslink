package com.sportlink.controller;

import com.sportlink.dto.NotificationResponse;
import com.sportlink.model.Notification;
import com.sportlink.model.User;
import com.sportlink.repository.NotificationRepository;
import com.sportlink.repository.UserRepository;
import com.sportlink.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @GetMapping("/me")
    public ResponseEntity<List<NotificationResponse>> mine(@AuthenticationPrincipal org.springframework.security.core.userdetails.User principal) {
        return ResponseEntity.ok(notificationService.forUser(currentUser(principal)).stream().map(NotificationResponse::from).toList());
    }

    @GetMapping("/me/unread-count")
    public ResponseEntity<Map<String, Long>> unreadCount(@AuthenticationPrincipal org.springframework.security.core.userdetails.User principal) {
        return ResponseEntity.ok(Map.of("unread", notificationService.unreadCount(currentUser(principal))));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<Void> markRead(@PathVariable Long id, @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal) {
        User user = currentUser(principal);
        Notification notification = notificationRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        if (!notification.getUser().getId().equals(user.getId())) throw new IllegalArgumentException("Notification does not belong to current user");
        notificationService.markRead(notification);
        return ResponseEntity.noContent().build();
    }

    private User currentUser(org.springframework.security.core.userdetails.User principal) {
        return userRepository.findByEmail(principal.getUsername()).orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}
