package com.sportlink.controller;

import com.sportlink.dto.RoadmapResponse;
import com.sportlink.model.User;
import com.sportlink.repository.UserRepository;
import com.sportlink.service.RoadmapService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/roadmap")
@RequiredArgsConstructor
public class RoadmapController {

    private final RoadmapService roadmapService;
    private final UserRepository userRepository;

    /** AI-generated roadmap for the currently authenticated player. */
    @GetMapping("/me")
    public ResponseEntity<RoadmapResponse> myRoadmap(
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal) {
        User user = userRepository.findByEmail(principal.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return ResponseEntity.ok(roadmapService.generateAndStore(user));
    }

    /** Coach/manager view of a specific player's roadmap. */
    @GetMapping("/{userId}")
    public ResponseEntity<RoadmapResponse> roadmapFor(@PathVariable Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return ResponseEntity.ok(roadmapService.generateAndStore(user));
    }
}
