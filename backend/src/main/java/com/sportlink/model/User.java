package com.sportlink.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    @JsonIgnore
    private String password;

    @Column(nullable = false)
    private String fullName;

    // Backward-compatible primary role column. The complete role set lives in user_roles.
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role primaryRole;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "role", nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Set<Role> roles = new LinkedHashSet<>();

    @Enumerated(EnumType.STRING)
    private PlayerLevel level;

    // Backward-compatible single-sport column. The full sport set lives in user_sports.
    private String sport;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_sports", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "sport", nullable = false)
    @Builder.Default
    private Set<String> sports = new LinkedHashSet<>();

    private String location;

    @Column(length = 1500)
    private String bio;

    @Column(name = "profile_image_url")
    private String profileImageUrl;

    @Builder.Default
    private Integer points = 0;

    @ManyToOne
    @JoinColumn(name = "club_id")
    @JsonIgnore
    private Club club;

    @Builder.Default
    private Instant createdAt = Instant.now();

    @PrePersist
    @PreUpdate
    private void syncLegacyFields() {
        if (primaryRole == null && roles != null && !roles.isEmpty()) {
            primaryRole = roles.iterator().next();
        }
        if ((roles == null || roles.isEmpty()) && primaryRole != null) {
            if (roles == null) roles = new LinkedHashSet<>();
            roles.add(primaryRole);
        }
        if ((sport == null || sport.isBlank()) && sports != null && !sports.isEmpty()) {
            sport = sports.iterator().next();
        }
        if ((sports == null || sports.isEmpty()) && sport != null && !sport.isBlank()) {
            if (sports == null) sports = new LinkedHashSet<>();
            sports.add(sport);
        }
    }
}
