package com.sportlink.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AchievementRequest {
    @NotBlank
    private String title;
    private String description;
    private String category;
    private Integer pointsAwarded = 10;
}
