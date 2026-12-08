package com.toursphere.booking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Reservation> findByBusinessIdOrderByCreatedAtDesc(Long businessId);

    List<Reservation> findByGuideIdOrderByCreatedAtDesc(Long guideId);

    long countByStatus(ReservationStatus status);

    long countByUserId(Long userId);

    boolean existsByConfirmationCode(String confirmationCode);

    List<Reservation> findByCreatedAtAfter(java.time.Instant since);

    List<Reservation> findTop10ByOrderByCreatedAtDesc();

    @Query("select coalesce(sum(r.totalAmount), 0) from Reservation r where r.status in (com.toursphere.booking.ReservationStatus.CONFIRMED, com.toursphere.booking.ReservationStatus.COMPLETED)")
    BigDecimal sumConfirmedRevenue();
}
