package com.sportlink.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class LeaderboardEntry {
    private Long userId;
    private String fullName;
    private List<String> roles;
    private List<String> sports;
    private Integer points;
    private String topBadge;
}
