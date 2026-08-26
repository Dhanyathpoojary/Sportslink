package com.sportlink.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "federations")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Federation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private String country;

    @OneToMany(mappedBy = "federation")
    @JsonIgnore
    @Builder.Default
    private List<League> leagues = new ArrayList<>();
}
