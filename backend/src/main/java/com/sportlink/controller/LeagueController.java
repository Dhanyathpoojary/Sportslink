package com.sportlink.controller;

import com.sportlink.dto.LeagueResponse;
import com.sportlink.model.League;
import com.sportlink.model.User;
import com.sportlink.repository.UserRepository;
import com.sportlink.service.LeagueService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leagues")
@RequiredArgsConstructor
public class LeagueController {
    private final LeagueService leagueService;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<LeagueResponse>> all() {
        return ResponseEntity.ok(leagueService.findAll().stream().map(LeagueResponse::from).toList());
    }

    @PostMapping
    public ResponseEntity<LeagueResponse> create(@RequestBody League league) {
        return ResponseEntity.ok(LeagueResponse.from(leagueService.create(league)));
    }

    @PostMapping("/{id}/register")
    public ResponseEntity<LeagueResponse> register(@AuthenticationPrincipal org.springframework.security.core.userdetails.User principal,
                                                    @PathVariable Long id) {
        User player = userRepository.findByEmail(principal.getUsername()).orElseThrow(() -> new IllegalArgumentException("User not found"));
        return ResponseEntity.ok(LeagueResponse.from(leagueService.registerPlayer(player, id)));
    }
}
