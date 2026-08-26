package com.sportlink.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "achievement_media")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AchievementMedia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "achievement_id", nullable = false)
    @JsonIgnore
    private Achievement achievement;

    @Column(nullable = false)
    private String url;

    @Column(nullable = false)
    private String mediaType;

    private String originalName;
}
