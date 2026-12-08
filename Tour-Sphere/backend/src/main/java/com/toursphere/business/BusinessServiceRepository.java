package com.toursphere.business;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BusinessServiceRepository extends JpaRepository<BusinessService, Long> {

    List<BusinessService> findByBusinessId(Long businessId);

    List<BusinessService> findByBusinessIdAndAvailableTrue(Long businessId);

    List<BusinessService> findByAvailableTrue();
}
