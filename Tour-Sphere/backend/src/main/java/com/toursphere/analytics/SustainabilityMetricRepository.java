package com.toursphere.analytics;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SustainabilityMetricRepository extends JpaRepository<SustainabilityMetric, Long> {

    List<SustainabilityMetric> findByDestinationIdOrderByMetricDateDesc(Long destinationId);

    Optional<SustainabilityMetric> findTopByDestinationIdOrderByMetricDateDesc(Long destinationId);

    List<SustainabilityMetric> findAllByOrderByMetricDateDesc();
}
