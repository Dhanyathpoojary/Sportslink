package com.sportlink.repository;

import com.sportlink.model.Badge;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BadgeRepository extends JpaRepository<Badge, Long> {
    List<Badge> findByMinPointsLessThanEqualOrderByMinPointsAsc(Integer points);
}
