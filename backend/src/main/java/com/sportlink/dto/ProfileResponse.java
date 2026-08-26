package com.sportlink.dto;

import com.sportlink.model.PlayerLevel;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
@AllArgsConstructor
public class ProfileResponse {
    private Long id;
    private String email;
    private String fullName;
    private String primaryRole;
    private List<String> roles;
    private PlayerLevel level;
    private List<String> sports;
    private String location;
    private String bio;
    private String profileImageUrl;
    private Integer points;
    private String badge;
    private Long achievementCount;
    private Instant createdAt;
}
