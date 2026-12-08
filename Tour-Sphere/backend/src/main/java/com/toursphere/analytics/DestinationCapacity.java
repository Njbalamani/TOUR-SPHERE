package com.toursphere.analytics;

import com.toursphere.common.BaseEntity;
import com.toursphere.destination.Destination;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "destination_capacity")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DestinationCapacity extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destination_id", nullable = false, unique = true)
    private Destination destination;

    @Builder.Default
    @Column(name = "daily_capacity", nullable = false)
    private Integer dailyCapacity = 5000;

    @Builder.Default
    @Column(name = "current_occupancy", nullable = false)
    private Integer currentOccupancy = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "crowding_level", nullable = false, length = 20)
    private CrowdingLevel crowdingLevel;

    @Builder.Default
    @Column(name = "threshold_pct", nullable = false)
    private Integer thresholdPct = 85;

    public double utilizationPct() {
        if (dailyCapacity == null || dailyCapacity <= 0) {
            return 0.0;
        }
        return Math.round((currentOccupancy * 10000.0) / dailyCapacity) / 100.0;
    }
}
