package com.sportlink.dto;

import com.sportlink.model.PlayerLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class RoadmapResponse {
    private PlayerLevel currentLevel;
    private PlayerLevel suggestedNextLevel;
    private String suggestion;
    private List<ClubSuggestion> recommendedClubs;
    private List<LeagueSuggestion> recommendedLeagues;

    @Data
    @AllArgsConstructor
    public static class ClubSuggestion {
        private Long id;
        private String name;
        private String location;
    }

    @Data
    @AllArgsConstructor
    public static class LeagueSuggestion {
        private Long id;
        private String name;
        private String tier;
    }
}
