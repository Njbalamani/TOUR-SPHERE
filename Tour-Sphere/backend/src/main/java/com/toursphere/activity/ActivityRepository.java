package com.toursphere.activity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ActivityRepository extends JpaRepository<Activity, Long> {

    List<Activity> findByDestinationIdAndActiveTrue(Long destinationId);

    long countByActiveTrue();

    @Query("""
            select a from Activity a
            where a.active = true
              and (:destinationId = -1 or a.destination.id = :destinationId)
              and (:q = '' or lower(a.name) like lower(concat('%', :q, '%'))
                   or lower(coalesce(a.category, '')) like lower(concat('%', :q, '%')))
            order by a.name
            """)
    List<Activity> search(@Param("destinationId") Long destinationId, @Param("q") String q);
}
