package com.sportlink.service;

import com.sportlink.dto.ProfileResponse;
import com.sportlink.dto.ProfileUpdateRequest;
import com.sportlink.model.Role;
import com.sportlink.model.User;
import com.sportlink.repository.AchievementRepository;
import com.sportlink.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashSet;

@Service
@RequiredArgsConstructor
public class ProfileService {
    private final UserRepository userRepository;
    private final AchievementRepository achievementRepository;
    private final BadgeService badgeService;
    private final MediaStorageService mediaStorageService;

    public ProfileResponse get(User user) {
        long count = achievementRepository.countByUser(user);
        String badge = badgeService.currentBadgeForPoints(user.getPoints() == null ? 0 : user.getPoints())
                .map(b -> b.getName()).orElse("Rookie");
        return toResponse(user, badge, count);
    }

    public ProfileResponse update(User user, ProfileUpdateRequest request) {
        if (request.getFullName() != null && !request.getFullName().isBlank()) user.setFullName(request.getFullName().trim());
        user.setBio(request.getBio());
        user.setLocation(request.getLocation());

        LinkedHashSet<Role> roles = new LinkedHashSet<>(request.getRoles());
        if (roles.isEmpty()) throw new IllegalArgumentException("At least one role is required");
        LinkedHashSet<String> sports = normalizeSports(request.getSports());
        if (sports.isEmpty()) throw new IllegalArgumentException("At least one sport is required");

        user.setRoles(roles);
        user.setPrimaryRole(roles.iterator().next());
        user.setSports(sports);
        user.setSport(sports.iterator().next());
        user.setLevel(roles.contains(Role.PLAYER)
                ? (request.getLevel() == null ? com.sportlink.model.PlayerLevel.SCHOOL : request.getLevel())
                : null);

        userRepository.save(user);
        return get(user);
    }

    public ProfileResponse uploadProfileImage(User user, MultipartFile file) {
        String url = mediaStorageService.store(file, "profile");
        user.setProfileImageUrl(url);
        userRepository.save(user);
        return get(user);
    }

    private LinkedHashSet<String> normalizeSports(java.util.List<String> sports) {
        LinkedHashSet<String> result = new LinkedHashSet<>();
        if (sports != null) {
            sports.stream()
                    .filter(s -> s != null && !s.isBlank())
                    .map(String::trim)
                    .forEach(result::add);
        }
        return result;
    }

    private ProfileResponse toResponse(User user, String badge, long count) {
        return new ProfileResponse(
                user.getId(), user.getEmail(), user.getFullName(),
                user.getPrimaryRole() == null ? null : user.getPrimaryRole().name(),
                user.getRoles().stream().map(Enum::name).toList(),
                user.getLevel(),
                user.getSports().stream().toList(),
                user.getLocation(), user.getBio(), user.getProfileImageUrl(),
                user.getPoints(), badge, count, user.getCreatedAt()
        );
    }
}
