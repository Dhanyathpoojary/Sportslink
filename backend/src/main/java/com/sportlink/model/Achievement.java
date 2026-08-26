package com.sportlink.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "achievements")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Achievement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @Column(nullable = false)
    private String title;

    @Column(length = 1500)
    private String description;

    private String category;

    @Builder.Default
    @Column(name = "points_awarded")
    private Integer pointsAwarded = 10;

    @Builder.Default
    private Instant createdAt = Instant.now();

    @OneToMany(fetch = FetchType.EAGER, mappedBy = "achievement", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<AchievementMedia> media = new ArrayList<>();
}
