package com.sportlink.dto;

import com.sportlink.model.Recommendation;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;

@Data
@AllArgsConstructor
public class RecommendationResponse {
    private Long id;
    private String type;
    private String title;
    private String description;
    private String reason;
    private String targetType;
    private Long targetId;
    private String targetName;
    private String targetLocation;
    private Integer score;
    private Instant createdAt;

    public static RecommendationResponse from(Recommendation r) {
        return new RecommendationResponse(
                r.getId(), r.getType(), r.getTitle(), r.getDescription(), r.getReason(),
                r.getTargetType(), r.getTargetId(), r.getTargetName(), r.getTargetLocation(),
                r.getScore(), r.getCreatedAt()
        );
    }
}
