package com.toursphere.business;

import com.toursphere.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "business_services")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BusinessService extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "business_id", nullable = false)
    private TourismBusiness business;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(length = 1200)
    private String description;

    @Column(length = 80)
    private String category;

    @Column(name = "price_amount", precision = 12, scale = 2)
    private BigDecimal priceAmount;

    @Column(length = 8)
    private String currency;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    private Integer capacity;

    @Builder.Default
    @Column(nullable = false)
    private boolean available = true;

    private Double latitude;

    private Double longitude;

    @Column(name = "image_url", length = 500)
    private String imageUrl;
}
