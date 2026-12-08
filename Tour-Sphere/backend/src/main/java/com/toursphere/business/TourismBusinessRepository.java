package com.toursphere.business;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TourismBusinessRepository extends JpaRepository<TourismBusiness, Long> {

    List<TourismBusiness> findByOwnerId(Long ownerId);

    long countByActiveTrue();

    long countByVerificationStatus(VerificationStatus status);

    @Query("""
            select b from TourismBusiness b
            where b.active = true
              and (:q = '' or lower(b.name) like lower(concat('%', :q, '%'))
                   or lower(coalesce(b.description, '')) like lower(concat('%', :q, '%')))
              and (:type is null or b.type = :type)
              and (:destinationId = -1 or b.destination.id = :destinationId)
            """)
    Page<TourismBusiness> search(@Param("q") String q,
                                 @Param("type") BusinessType type,
                                 @Param("destinationId") Long destinationId,
                                 Pageable pageable);

    @Query("""
            select b from TourismBusiness b
            where b.active = true and b.verificationStatus = com.toursphere.business.VerificationStatus.VERIFIED
            order by b.averageRating desc
            """)
    List<TourismBusiness> findTopVerified(Pageable pageable);
}
