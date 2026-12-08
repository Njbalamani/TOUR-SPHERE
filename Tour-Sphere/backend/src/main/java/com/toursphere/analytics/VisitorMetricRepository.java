package com.toursphere.analytics;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface VisitorMetricRepository extends JpaRepository<VisitorMetric, Long> {

    List<VisitorMetric> findByDestinationIdAndMetricDateBetweenOrderByMetricDateAsc(
            Long destinationId, LocalDate from, LocalDate to);

    List<VisitorMetric> findByDestinationIdOrderByMetricDateDesc(Long destinationId);

    @Query("select coalesce(sum(v.visitorCount), 0) from VisitorMetric v")
    long totalVisitors();

    @Query("select coalesce(sum(v.visitorCount), 0) from VisitorMetric v where v.destination.id = :destinationId")
    long totalVisitorsForDestination(Long destinationId);
}
