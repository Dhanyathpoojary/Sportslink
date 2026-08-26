package com.sportlink.service;

import com.sportlink.ai.RoadmapEngine;
import com.sportlink.dto.RoadmapResponse;
import com.sportlink.model.PlayerLevel;
import com.sportlink.model.Roadmap;
import com.sportlink.model.User;
import com.sportlink.repository.AchievementRepository;
import com.sportlink.repository.RoadmapRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RoadmapService {

    private final RoadmapEngine roadmapEngine;
    private final RoadmapRepository roadmapRepository;
    private final AchievementRepository achievementRepository;

    public RoadmapResponse generateAndStore(User player) {
        long achievementCount = achievementRepository.countByUser(player);
        RoadmapResponse response = roadmapEngine.generateRoadmap(player, achievementCount);

        Roadmap record = Roadmap.builder()
                .user(player)
                .currentLevel(response.getCurrentLevel())
                .suggestedNextLevel(response.getSuggestedNextLevel())
                .suggestion(response.getSuggestion())
                .recommendedClubId(response.getRecommendedClubs().isEmpty() ? null :
                        response.getRecommendedClubs().get(0).getId())
                .recommendedLeagueId(response.getRecommendedLeagues().isEmpty() ? null :
                        response.getRecommendedLeagues().get(0).getId())
                .build();
        roadmapRepository.save(record);

        return response;
    }
}
