package com.sportlink.controller;

import com.sportlink.dto.ClubResponse;
import com.sportlink.model.Club;
import com.sportlink.model.User;
import com.sportlink.repository.UserRepository;
import com.sportlink.service.ClubService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/clubs")
@RequiredArgsConstructor
public class ClubController {
    private final ClubService clubService;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<ClubResponse>> all() {
        return ResponseEntity.ok(clubService.findAll().stream().map(ClubResponse::from).toList());
    }

    @PostMapping
    public ResponseEntity<ClubResponse> create(@RequestBody Club club) {
        return ResponseEntity.ok(ClubResponse.from(clubService.create(club)));
    }

    @GetMapping("/{id}/players")
    public ResponseEntity<List<Map<String, Object>>> players(@PathVariable Long id) {
        return ResponseEntity.ok(clubService.playersOf(id).stream().map(p -> Map.of(
                "id", p.getId(), "email", p.getEmail(), "fullName", p.getFullName(),
                "roles", p.getRoles().stream().map(Enum::name).toList(), "level", p.getLevel(),
                "sports", List.copyOf(p.getSports()), "points", p.getPoints()
        )).toList());
    }

    @PostMapping("/{id}/join")
    public ResponseEntity<ClubResponse> join(@AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
                                              @PathVariable Long id) {
        User player = userRepository.findByEmail(principal.getUsername()).orElseThrow(() -> new IllegalArgumentException("User not found"));
        return ResponseEntity.ok(ClubResponse.from(clubService.joinClub(player, id)));
    }
}
