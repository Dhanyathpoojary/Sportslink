package com.sportlink.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "roadmaps")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Roadmap {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @Enumerated(EnumType.STRING)
    private PlayerLevel currentLevel;

    @Enumerated(EnumType.STRING)
    private PlayerLevel suggestedNextLevel;

    @Column(length = 2000)
    private String suggestion;

    @Column(name = "recommended_club_id")
    private Long recommendedClubId;

    @Column(name = "recommended_league_id")
    private Long recommendedLeagueId;

    @Builder.Default
    private Instant generatedAt = Instant.now();
}
