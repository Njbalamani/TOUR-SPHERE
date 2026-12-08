package com.toursphere.destination;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DestinationCategoryRepository extends JpaRepository<DestinationCategory, Long> {
    Optional<DestinationCategory> findBySlug(String slug);

    boolean existsBySlug(String slug);

    List<DestinationCategory> findAllByOrderByNameAsc();
}
