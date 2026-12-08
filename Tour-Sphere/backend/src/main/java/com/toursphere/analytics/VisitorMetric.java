package com.toursphere.analytics;

import com.toursphere.common.BaseEntity;
import com.toursphere.destination.Destination;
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

import java.time.LocalDate;

@Entity
@Table(name = "visitor_metrics")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VisitorMetric extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destination_id", nullable = false)
    private Destination destination;

    @Column(name = "metric_date", nullable = false)
    private LocalDate metricDate;

    @Column(name = "visitor_count", nullable = false)
    private Integer visitorCount;

    @Builder.Default
    @Column(nullable = false)
    private boolean simulated = true;

    @Column(length = 120)
    private String source;

    @Column(name = "occupancy_estimate")
    private Double occupancyEstimate;
}
