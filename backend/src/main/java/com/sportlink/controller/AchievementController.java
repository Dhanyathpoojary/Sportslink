package com.sportlink.controller;

import com.sportlink.dto.AchievementRequest;
import com.sportlink.dto.AchievementResponse;
import com.sportlink.dto.LeaderboardEntry;
import com.sportlink.model.Achievement;
import com.sportlink.model.User;
import com.sportlink.repository.UserRepository;
import com.sportlink.service.AchievementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/achievements")
@RequiredArgsConstructor
public class AchievementController {
    private final AchievementService achievementService;
    private final UserRepository userRepository;

    @PostMapping
    public ResponseEntity<AchievementResponse> logJson(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @Valid @RequestBody AchievementRequest request) {
        Achievement achievement = achievementService.logAchievement(currentUser(principal), request, null);
        return ResponseEntity.ok(AchievementResponse.from(achievement));
    }

    @PostMapping(value = "/with-media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AchievementResponse> logWithMedia(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
            @RequestPart("title") String title,
            @RequestPart(value = "description", required = false) String description,
            @RequestPart(value = "category", required = false) String category,
            @RequestPart(value = "pointsAwarded", required = false) String pointsAwarded,
            @RequestPart(value = "files", required = false) MultipartFile[] files) {
        AchievementRequest request = new AchievementRequest();
        request.setTitle(title);
        request.setDescription(description);
        request.setCategory(category);
        try {
            request.setPointsAwarded(pointsAwarded == null || pointsAwarded.isBlank() ? 10 : Integer.parseInt(pointsAwarded));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("pointsAwarded must be a number");
        }
        Achievement achievement = achievementService.logAchievement(currentUser(principal), request, files);
        return ResponseEntity.ok(AchievementResponse.from(achievement));
    }

    @GetMapping("/user/{id}")
    public ResponseEntity<List<AchievementResponse>> forUser(@PathVariable Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        return ResponseEntity.ok(achievementService.feedForUser(user).stream().map(AchievementResponse::from).toList());
    }

    @GetMapping("/feed")
    public ResponseEntity<List<AchievementResponse>> feed() {
        return ResponseEntity.ok(achievementService.globalFeed().stream().map(AchievementResponse::from).toList());
    }

    @GetMapping("/leaderboard")
    public ResponseEntity<List<LeaderboardEntry>> leaderboard() {
        return ResponseEntity.ok(achievementService.leaderboard());
    }

    private User currentUser(org.springframework.security.core.userdetails.User principal) {
        return userRepository.findByEmail(principal.getUsername()).orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}
