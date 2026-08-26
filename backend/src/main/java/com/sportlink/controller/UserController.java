package com.sportlink.controller;

import com.sportlink.dto.ProfileResponse;
import com.sportlink.model.User;
import com.sportlink.repository.UserRepository;
import com.sportlink.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserRepository userRepository;
    private final ProfileService profileService;

    @GetMapping("/me")
    public ResponseEntity<ProfileResponse> me(@AuthenticationPrincipal org.springframework.security.core.userdetails.User principal) {
        return ResponseEntity.ok(profileService.get(currentUser(principal)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProfileResponse> get(@PathVariable Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        return ResponseEntity.ok(profileService.get(user));
    }

    private User currentUser(org.springframework.security.core.userdetails.User principal) {
        return userRepository.findByEmail(principal.getUsername()).orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}
