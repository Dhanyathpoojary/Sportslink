package com.sportlink.repository;

import com.sportlink.model.Recommendation;
import com.sportlink.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {
    List<Recommendation> findByUserOrderByScoreDescCreatedAtDesc(User user);
    void deleteByUser(User user);
}
