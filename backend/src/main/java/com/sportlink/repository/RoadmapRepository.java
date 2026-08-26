package com.sportlink.repository;

import com.sportlink.model.Roadmap;
import com.sportlink.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RoadmapRepository extends JpaRepository<Roadmap, Long> {
    List<Roadmap> findByUserOrderByGeneratedAtDesc(User user);
}
