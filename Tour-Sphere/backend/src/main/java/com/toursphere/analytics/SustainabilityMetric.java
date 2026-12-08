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
@Table(name = "sustainability_metrics")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SustainabilityMetric extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destination_id", nullable = false)
    private Destination destination;

    @Column(name = "metric_date", nullable = false)
    private LocalDate metricDate;

    @Column(name = "visitor_distribution_index")
    private Double visitorDistributionIndex;

    @Column(name = "capacity_utilization_pct")
    private Double capacityUtilizationPct;

    @Column(name = "seasonal_pressure_index")
    private Double seasonalPressureIndex;

    @Column(name = "public_facility_utilization_pct")
    private Double publicFacilityUtilizationPct;

    @Column(name = "local_business_participation_pct")
    private Double localBusinessParticipationPct;

    @Builder.Default
    @Column(nullable = false)
    private boolean estimated = true;

    @Column(length = 500)
    private String notes;
}
