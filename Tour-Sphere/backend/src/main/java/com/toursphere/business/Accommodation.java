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
@Table(name = "accommodations")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Accommodation extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "business_id", nullable = false)
    private TourismBusiness business;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(name = "room_type", length = 80)
    private String roomType;

    @Column(name = "max_guests")
    private Integer maxGuests;

    @Column(name = "price_per_night", precision = 12, scale = 2)
    private BigDecimal pricePerNight;

    @Column(length = 8)
    private String currency;

    @Column(name = "total_rooms")
    private Integer totalRooms;

    @Column(length = 500)
    private String amenities;

    @Builder.Default
    @Column(nullable = false)
    private boolean available = true;
}
