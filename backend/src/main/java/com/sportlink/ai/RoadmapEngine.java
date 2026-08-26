package com.sportlink.ai;

import com.sportlink.dto.RoadmapResponse;
import com.sportlink.model.*;
import com.sportlink.repository.ClubRepository;
import com.sportlink.repository.LeagueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Rule-based AI recommendation engine for player career progression.
 *
 * This is a lightweight, explainable "AI" (no external ML dependency required),
 * modeling a player's next step on the sports career ladder:
 *
 *   SCHOOL -> CLUB -> LEAGUE -> NATIONAL -> PROFESSIONAL
 *
 * It factors in: current level, accumulated points (engagement/performance proxy),
 * number of logged achievements, and current club/league membership, then
 * recommends concrete clubs/leagues matching the player's sport.
 *
 * Swap-in point: replace scoreForPromotion()/buildSuggestionText() with a call to
 * an external ML model or LLM service without changing the controller contract.
 */
@Component
@RequiredArgsConstructor
public class RoadmapEngine {

    private static final int POINTS_TO_ADVANCE_FROM_SCHOOL = 50;
    private static final int POINTS_TO_ADVANCE_FROM_CLUB = 150;
    private static final int POINTS_TO_ADVANCE_FROM_LEAGUE = 400;
    private static final int POINTS_TO_ADVANCE_FROM_NATIONAL = 900;

    private final ClubRepository clubRepository;
    private final LeagueRepository leagueRepository;

    public RoadmapResponse generateRoadmap(User player, long achievementCount) {
        PlayerLevel current = player.getLevel() != null ? player.getLevel() : PlayerLevel.SCHOOL;
        int points = player.getPoints() != null ? player.getPoints() : 0;

        PlayerLevel next = nextLevel(current);
        boolean readyToAdvance = isReadyToAdvance(current, points, achievementCount);

        String suggestion = buildSuggestionText(player, current, next, points, achievementCount, readyToAdvance);

        List<RoadmapResponse.ClubSuggestion> clubSuggestions = List.of();
        List<RoadmapResponse.LeagueSuggestion> leagueSuggestions = List.of();

        if (readyToAdvance) {
            if (current == PlayerLevel.SCHOOL || (current == PlayerLevel.CLUB && player.getClub() == null)) {
                clubSuggestions = clubRepository.findBySportIgnoreCase(
                        player.getSport() == null ? "" : player.getSport())
                        .stream()
                        .limit(3)
                        .map(c -> new RoadmapResponse.ClubSuggestion(c.getId(), c.getName(), c.getLocation()))
                        .collect(Collectors.toList());
            } else {
                leagueSuggestions = leagueRepository.findBySportIgnoreCase(
                        player.getSport() == null ? "" : player.getSport())
                        .stream()
                        .sorted(Comparator.comparing(League::getTier, Comparator.nullsLast(Comparator.naturalOrder())))
                        .limit(3)
                        .map(l -> new RoadmapResponse.LeagueSuggestion(l.getId(), l.getName(), l.getTier()))
                        .collect(Collectors.toList());
            }
        }

        return new RoadmapResponse(current, next, suggestion, clubSuggestions, leagueSuggestions);
    }

    private PlayerLevel nextLevel(PlayerLevel current) {
        return switch (current) {
            case SCHOOL -> PlayerLevel.CLUB;
            case CLUB -> PlayerLevel.LEAGUE;
            case LEAGUE -> PlayerLevel.NATIONAL;
            case NATIONAL -> PlayerLevel.PROFESSIONAL;
            case PROFESSIONAL -> PlayerLevel.PROFESSIONAL;
        };
    }

    private boolean isReadyToAdvance(PlayerLevel current, int points, long achievementCount) {
        int threshold = switch (current) {
            case SCHOOL -> POINTS_TO_ADVANCE_FROM_SCHOOL;
            case CLUB -> POINTS_TO_ADVANCE_FROM_CLUB;
            case LEAGUE -> POINTS_TO_ADVANCE_FROM_LEAGUE;
            case NATIONAL -> POINTS_TO_ADVANCE_FROM_NATIONAL;
            case PROFESSIONAL -> Integer.MAX_VALUE;
        };
        // Require both a points threshold AND a minimum logged achievement count,
        // so a player can't "buy" advancement with a single bulk point grant.
        return points >= threshold && achievementCount >= 3;
    }

    private String buildSuggestionText(User player, PlayerLevel current, PlayerLevel next,
                                        int points, long achievementCount, boolean ready) {
        String name = player.getFullName();
        if (!ready) {
            int remaining = pointsRemaining(current, points);
            return String.format(
                "%s, you're currently at %s level with %d points and %d logged achievements. " +
                "Keep training and logging achievements — you need about %d more points " +
                "(and at least 3 total achievements) to unlock a recommendation to move up to %s level.",
                name, current, points, achievementCount, Math.max(remaining, 0), next
            );
        }

        return switch (current) {
            case SCHOOL -> String.format(
                "Great progress, %s! Your %d points and %d achievements show you're ready to join a club. " +
                "Check out the recommended clubs below and reach out to a coach to arrange a trial.",
                name, points, achievementCount);
            case CLUB -> String.format(
                "%s, you've outgrown club-level competition (%d points, %d achievements). " +
                "It's time to register for a league. See the recommended leagues below.",
                name, points, achievementCount);
            case LEAGUE -> String.format(
                "%s, your league performance (%d points, %d achievements) puts you in contention for " +
                "national-level selection. Talk to your coach about trial opportunities and keep competing.",
                name, points, achievementCount);
            case NATIONAL -> String.format(
                "%s, outstanding national-level performance! With %d points and %d achievements, " +
                "you're on the radar for professional/federation scouting. Keep your profile active and visible.",
                name, points, achievementCount);
            case PROFESSIONAL -> String.format(
                "%s, you've reached the top of the competitive ladder. Focus on mentoring, " +
                "maintaining peak performance, and exploring professional contract or federation opportunities.",
                name);
        };
    }

    private int pointsRemaining(PlayerLevel current, int points) {
        int threshold = switch (current) {
            case SCHOOL -> POINTS_TO_ADVANCE_FROM_SCHOOL;
            case CLUB -> POINTS_TO_ADVANCE_FROM_CLUB;
            case LEAGUE -> POINTS_TO_ADVANCE_FROM_LEAGUE;
            case NATIONAL -> POINTS_TO_ADVANCE_FROM_NATIONAL;
            case PROFESSIONAL -> 0;
        };
        return threshold - points;
    }
}
