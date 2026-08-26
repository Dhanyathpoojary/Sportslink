package com.sportlink.service;

import com.sportlink.dto.AchievementRequest;
import com.sportlink.dto.LeaderboardEntry;
import com.sportlink.model.*;
import com.sportlink.repository.AchievementRepository;
import com.sportlink.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AchievementService {
    private final AchievementRepository achievementRepository;
    private final UserRepository userRepository;
    private final BadgeService badgeService;
    private final NotificationService notificationService;
    private final MediaStorageService mediaStorageService;

    public Achievement logAchievement(User user, AchievementRequest request, MultipartFile[] files) {
        int points = request.getPointsAwarded() == null ? 10 : Math.max(1, Math.min(100, request.getPointsAwarded()));
        Achievement achievement = Achievement.builder()
                .user(user)
                .title(request.getTitle().trim())
                .description(request.getDescription())
                .category(request.getCategory())
                .pointsAwarded(points)
                .build();

        int before = user.getPoints() == null ? 0 : user.getPoints();
        user.setPoints(before + points);
        userRepository.save(user);

        if (files != null) {
            Arrays.stream(files).filter(f -> f != null && !f.isEmpty()).forEach(file -> {
                String url = mediaStorageService.store(file, "achievements");
                achievement.getMedia().add(AchievementMedia.builder()
                        .achievement(achievement)
                        .url(url)
                        .mediaType(file.getContentType() == null ? "application/octet-stream" : file.getContentType())
                        .originalName(file.getOriginalFilename())
                        .build());
            });
        }

        achievementRepository.save(achievement);

        Optional<Badge> beforeBadge = badgeService.currentBadgeForPoints(before);
        Optional<Badge> afterBadge = badgeService.currentBadgeForPoints(user.getPoints());
        if (afterBadge.isPresent() && (beforeBadge.isEmpty() || !afterBadge.get().getId().equals(beforeBadge.get().getId()))) {
            notificationService.notify(user, "BADGE", "Congratulations! You unlocked the " + afterBadge.get().getName() + " badge.");
        }
        return achievement;
    }

    public List<Achievement> feedForUser(User user) {
        return achievementRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public List<Achievement> globalFeed() {
        return achievementRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<LeaderboardEntry> leaderboard() {
        return userRepository.findTop50ByOrderByPointsDesc().stream()
                .map(u -> new LeaderboardEntry(
                        u.getId(), u.getFullName(),
                        u.getRoles().stream().map(Enum::name).toList(),
                        List.copyOf(u.getSports()),
                        u.getPoints(),
                        badgeService.currentBadgeForPoints(u.getPoints() == null ? 0 : u.getPoints())
                                .map(Badge::getName).orElse("Rookie")
                ))
                .collect(Collectors.toList());
    }
}
