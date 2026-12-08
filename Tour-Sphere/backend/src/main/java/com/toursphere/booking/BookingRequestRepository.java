package com.toursphere.booking;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRequestRepository extends JpaRepository<BookingRequest, Long> {

    List<BookingRequest> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<BookingRequest> findByBusinessIdOrderByCreatedAtDesc(Long businessId);

    long countByStatus(BookingRequestStatus status);
}
