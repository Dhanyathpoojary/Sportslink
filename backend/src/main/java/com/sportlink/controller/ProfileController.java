package com.sportlink.controller;

import com.sportlink.dto.ProfileResponse;
import com.sportlink.dto.ProfileUpdateRequest;
import com.sportlink.model.User;
import com.sportlink.repository.UserRepository;
import com.sportlink.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {
    private final UserRepository userRepository;
    private final ProfileService profileService;

    @GetMapping("/me")
    public ResponseEntity<ProfileResponse> me(@AuthenticationPrincipal org.springframework.security.core.userdetails.User principal) {
        return ResponseEntity.ok(profileService.get(currentUser(principal)));
    }

    @PutMapping("/me")
    public ResponseEntity<ProfileResponse> update(@AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
                                                  @Valid @RequestBody ProfileUpdateRequest request) {
        return ResponseEntity.ok(profileService.update(currentUser(principal), request));
    }

    @PostMapping(value = "/me/photo", consumes = "multipart/form-data")
    public ResponseEntity<ProfileResponse> photo(@AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
                                                  @RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(profileService.uploadProfileImage(currentUser(principal), file));
    }

    private User currentUser(org.springframework.security.core.userdetails.User principal) {
        return userRepository.findByEmail(principal.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}
