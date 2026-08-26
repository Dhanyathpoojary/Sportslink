package com.sportlink.repository;

import com.sportlink.model.Club;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClubRepository extends JpaRepository<Club, Long> {
    List<Club> findBySportIgnoreCase(String sport);
    List<Club> findByLocationContainingIgnoreCase(String location);
}
