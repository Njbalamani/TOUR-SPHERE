package com.toursphere.destination;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttractionRepository extends JpaRepository<Attraction, Long> {
    List<Attraction> findByDestinationIdOrderByNameAsc(Long destinationId);
}
