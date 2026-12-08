package com.toursphere.guide;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface GuideAvailabilityRepository extends JpaRepository<GuideAvailability, Long> {

    List<GuideAvailability> findByGuideIdOrderByAvailableDateAsc(Long guideId);

    List<GuideAvailability> findByGuideIdAndAvailableDateBetween(Long guideId, LocalDate from, LocalDate to);

    void deleteByGuideIdAndAvailableDate(Long guideId, LocalDate availableDate);
}
