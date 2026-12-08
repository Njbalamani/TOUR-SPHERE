package com.toursphere.business;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccommodationRepository extends JpaRepository<Accommodation, Long> {
    List<Accommodation> findByBusinessId(Long businessId);

    List<Accommodation> findByBusinessIdAndAvailableTrue(Long businessId);
}
