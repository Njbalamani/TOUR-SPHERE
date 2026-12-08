package com.toursphere.recommendation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecommendationResultRepository extends JpaRepository<RecommendationResult, Long> {

    List<RecommendationResult> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<RecommendationResult> findTop10ByOrderByCreatedAtDesc();
}
