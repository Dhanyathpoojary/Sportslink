package com.sportlink.dto;

import com.sportlink.model.Notification;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;

@Data
@AllArgsConstructor
public class NotificationResponse {
    private Long id;
    private String type;
    private String message;
    private Boolean isRead;
    private Instant createdAt;

    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(n.getId(), n.getType(), n.getMessage(), n.getIsRead(), n.getCreatedAt());
    }
}
