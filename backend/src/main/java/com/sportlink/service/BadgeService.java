package com.sportlink.service;

import com.sportlink.model.Badge;
import com.sportlink.repository.BadgeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/** Gamification logic: resolves which badge tier a player currently qualifies for. */
@Service
@RequiredArgsConstructor
public class BadgeService {

    private final BadgeRepository badgeRepository;

    public Optional<Badge> currentBadgeForPoints(int points) {
        List<Badge> unlocked = badgeRepository.findByMinPointsLessThanEqualOrderByMinPointsAsc(points);
        if (unlocked.isEmpty()) return Optional.empty();
        return Optional.of(unlocked.get(unlocked.size() - 1)); // highest unlocked
    }

    public Optional<Badge> nextBadgeForPoints(int points) {
        return badgeRepository.findAll().stream()
                .filter(b -> b.getMinPoints() != null && b.getMinPoints() > points)
                .min((a, b) -> Integer.compare(a.getMinPoints(), b.getMinPoints()));
    }
}
