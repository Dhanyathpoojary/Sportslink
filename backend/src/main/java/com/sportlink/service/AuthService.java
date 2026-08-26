package com.sportlink.service;

import com.sportlink.dto.AuthResponse;
import com.sportlink.dto.LoginRequest;
import com.sportlink.dto.ProfileResponse;
import com.sportlink.dto.RegisterRequest;
import com.sportlink.model.Role;
import com.sportlink.model.User;
import com.sportlink.repository.UserRepository;
import com.sportlink.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final BadgeService badgeService;
    private final AchievementService achievementService;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("An account with this email already exists");
        }
        if (request.getRoles() == null || request.getRoles().isEmpty()) {
            throw new IllegalArgumentException("Select at least one role");
        }
        if (request.getSports() == null || request.getSports().isEmpty()) {
            throw new IllegalArgumentException("Select at least one sport");
        }

        LinkedHashSet<Role> roles = new LinkedHashSet<>(request.getRoles());
        LinkedHashSet<String> sports = new LinkedHashSet<>(request.getSports());
        Role primary = roles.iterator().next();

        User user = User.builder()
                .email(request.getEmail().trim().toLowerCase())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName().trim())
                .primaryRole(primary)
                .roles(roles)
                .level(roles.contains(Role.PLAYER) ? (request.getLevel() == null ? com.sportlink.model.PlayerLevel.SCHOOL : request.getLevel()) : null)
                .sports(sports)
                .sport(sports.iterator().next())
                .location(request.getLocation())
                .bio(request.getBio())
                .points(0)
                .build();

        userRepository.save(user);
        return buildAuthResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail().trim().toLowerCase(), request.getPassword()));

        User user = userRepository.findByEmail(request.getEmail().trim().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        List<String> roles = new ArrayList<>();
        user.getRoles().forEach(r -> roles.add(r.name()));
        if (roles.isEmpty() && user.getPrimaryRole() != null) roles.add(user.getPrimaryRole().name());

        var userDetails = org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities(roles.stream().map(r -> "ROLE_" + r).toArray(String[]::new))
                .build();

        var claims = new java.util.HashMap<String, Object>();
        claims.put("userId", user.getId());
        claims.put("roles", roles);
        claims.put("primaryRole", user.getPrimaryRole().name());
        String token = jwtService.generateToken(userDetails, claims);

        return new AuthResponse(token, user.getId(), user.getEmail(), user.getFullName(),
                user.getPrimaryRole().name(), roles, new ArrayList<>(user.getSports()));
    }
}
