package com.sportlink.repository;

import com.sportlink.model.Achievement;
import com.sportlink.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AchievementRepository extends JpaRepository<Achievement, Long> {
    List<Achievement> findByUserOrderByCreatedAtDesc(User user);
    List<Achievement> findAllByOrderByCreatedAtDesc();
    long countByUser(User user);
}
