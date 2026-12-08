package com.toursphere.review;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByTargetTypeAndTargetIdOrderByCreatedAtDesc(ReviewTargetType type, Long targetId);

    List<Review> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Review> findByUserIdAndTargetTypeAndTargetId(Long userId, ReviewTargetType type, Long targetId);

    long countByTargetTypeAndTargetId(ReviewTargetType type, Long targetId);

    @Query("select coalesce(avg(r.rating), 0) from Review r where r.targetType = :type and r.targetId = :targetId")
    Double averageRating(@Param("type") ReviewTargetType type, @Param("targetId") Long targetId);

    @Query("select count(r) from Review r")
    long countAllReviews();
}
