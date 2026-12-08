package com.toursphere.analytics;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DestinationCapacityRepository extends JpaRepository<DestinationCapacity, Long> {

    Optional<DestinationCapacity> findByDestinationId(Long destinationId);

    List<DestinationCapacity> findAllByOrderByCurrentOccupancyDesc();
}
