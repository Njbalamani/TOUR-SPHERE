package com.toursphere.event;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TourismEventRepository extends JpaRepository<TourismEvent, Long> {

    List<TourismEvent> findByStatusOrderByStartDateAsc(EventStatus status);

    long countByStatus(EventStatus status);

    @Query("""
            select e from TourismEvent e
            where (:status is null or e.status = :status)
              and (:destinationId = -1 or e.destination.id = :destinationId)
              and (:q = '' or lower(e.name) like lower(concat('%', :q, '%'))
                   or lower(coalesce(e.category, '')) like lower(concat('%', :q, '%')))
            order by e.startDate asc
            """)
    List<TourismEvent> search(@Param("status") EventStatus status,
                              @Param("destinationId") Long destinationId,
                              @Param("q") String q);

    @Query("""
            select e from TourismEvent e
            where e.status = com.toursphere.event.EventStatus.PUBLISHED
              and e.endDate >= :today
            order by e.startDate asc
            """)
    List<TourismEvent> findUpcoming(@Param("today") LocalDate today);
}
