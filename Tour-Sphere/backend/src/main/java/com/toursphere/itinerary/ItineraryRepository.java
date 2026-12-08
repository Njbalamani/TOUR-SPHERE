package com.toursphere.itinerary;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ItineraryRepository extends JpaRepository<Itinerary, Long> {

    List<Itinerary> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Itinerary> findByShareToken(String shareToken);

    long countByUserId(Long userId);
}
