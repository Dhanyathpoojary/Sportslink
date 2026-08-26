package com.sportlink.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "leagues")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class League {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String sport;
    private String tier;

    @ManyToOne
    @JoinColumn(name = "federation_id")
    @JsonIgnore
    private Federation federation;

    @OneToMany(mappedBy = "league")
    @JsonIgnore
    @Builder.Default
    private List<Club> clubs = new ArrayList<>();
}
