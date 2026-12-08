package com.toursphere.destination;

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
@Table(name = "attractions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Attraction extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destination_id", nullable = false)
    private Destination destination;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(length = 800)
    private String description;

    @Column(length = 80)
    private String category;

    private Double latitude;

    private Double longitude;

    @Column(name = "entry_fee", precision = 12, scale = 2)
    private BigDecimal entryFee;

    @Column(length = 255)
    private String openingHours;

    @Builder.Default
    @Column(name = "family_friendly", nullable = false)
    private boolean familyFriendly = true;
}
