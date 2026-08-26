package com.sportlink.dto;

import com.sportlink.model.Achievement;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
@AllArgsConstructor
public class AchievementResponse {
    private Long id;
    private Long userId;
    private String authorName;
    private String title;
    private String description;
    private String category;
    private Integer pointsAwarded;
    private Instant createdAt;
    private List<MediaResponse> media;

    public static AchievementResponse from(Achievement a) {
        return new AchievementResponse(
                a.getId(),
                a.getUser().getId(),
                a.getUser().getFullName(),
                a.getTitle(),
                a.getDescription(),
                a.getCategory(),
                a.getPointsAwarded(),
                a.getCreatedAt(),
                a.getMedia().stream().map(MediaResponse::from).toList()
        );
    }
}
