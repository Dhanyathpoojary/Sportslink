package com.sportlink.controller;

import com.sportlink.dto.RecommendationResponse;
import com.sportlink.model.User;
import com.sportlink.repository.UserRepository;
import com.sportlink.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationController {
    private final RecommendationService recommendationService;
    private final UserRepository userRepository;

    @GetMapping("/me")
    public ResponseEntity<List<RecommendationResponse>> mine(@AuthenticationPrincipal org.springframework.security.core.userdetails.User principal) {
        User user = currentUser(principal);
        return ResponseEntity.ok(recommendationService.refresh(user));
    }

    @GetMapping("/me/saved")
    public ResponseEntity<List<RecommendationResponse>> saved(@AuthenticationPrincipal org.springframework.security.core.userdetails.User principal) {
        return ResponseEntity.ok(recommendationService.get(currentUser(principal)));
    }

    private User currentUser(org.springframework.security.core.userdetails.User principal) {
        return userRepository.findByEmail(principal.getUsername()).orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}
