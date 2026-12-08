package com.toursphere.guide;

import com.toursphere.business.VerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GuideRepository extends JpaRepository<Guide, Long> {

    Optional<Guide> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    long countByVerificationStatus(VerificationStatus status);

    @Query("""
            select g from Guide g
            where g.available = true
              and (:destinationId = -1 or g.destination.id = :destinationId)
              and (:q = '' or lower(g.displayName) like lower(concat('%', :q, '%'))
                   or lower(coalesce(g.languages, '')) like lower(concat('%', :q, '%'))
                   or lower(coalesce(g.specializations, '')) like lower(concat('%', :q, '%')))
            order by g.averageRating desc
            """)
    List<Guide> search(@Param("destinationId") Long destinationId, @Param("q") String q);
}
