package com.toursphere.analytics;

import com.toursphere.common.exception.ResourceNotFoundException;
import com.toursphere.destination.Destination;
import com.toursphere.destination.DestinationRepository;
import com.toursphere.websocket.OperationalUpdatePublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AnalyticsService {

    private final VisitorMetricRepository visitorMetricRepository;
    private final DestinationCapacityRepository capacityRepository;
    private final SustainabilityMetricRepository sustainabilityRepository;
    private final DestinationRepository destinationRepository;
    private final OperationalUpdatePublisher publisher;

    public AnalyticsService(VisitorMetricRepository visitorMetricRepository,
                            DestinationCapacityRepository capacityRepository,
                            SustainabilityMetricRepository sustainabilityRepository,
                            DestinationRepository destinationRepository,
                            OperationalUpdatePublisher publisher) {
        this.visitorMetricRepository = visitorMetricRepository;
        this.capacityRepository = capacityRepository;
        this.sustainabilityRepository = sustainabilityRepository;
        this.destinationRepository = destinationRepository;
        this.publisher = publisher;
    }

    @Transactional
    public AnalyticsDtos.VisitorMetricDto ingestVisitorMetric(AnalyticsDtos.IngestVisitorMetricRequest request) {
        Destination destination = destinationRepository.findById(request.destinationId())
                .orElseThrow(() -> new ResourceNotFoundException("Destination", request.destinationId()));
        VisitorMetric metric = VisitorMetric.builder()
                .destination(destination)
                .metricDate(request.metricDate())
                .visitorCount(request.visitorCount())
                .simulated(request.simulated() == null || request.simulated())
                .source(request.source() == null ? "manual" : request.source())
                .occupancyEstimate(request.occupancyEstimate())
                .build();
        visitorMetricRepository.save(metric);

        DestinationCapacity capacity = capacityRepository.findByDestinationId(destination.getId())
                .orElseGet(() -> DestinationCapacity.builder()
                        .destination(destination)
                        .dailyCapacity(5000)
                        .currentOccupancy(0)
                        .thresholdPct(85)
                        .crowdingLevel(CrowdingLevel.LOW)
                        .build());
        capacity.setCurrentOccupancy(request.visitorCount());
        capacity.setCrowdingLevel(crowdingLevel(capacity.utilizationPct()));
        capacityRepository.save(capacity);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("destinationId", destination.getId());
        payload.put("destinationName", destination.getName());
        payload.put("metricDate", metric.getMetricDate().toString());
        payload.put("visitorCount", metric.getVisitorCount());
        payload.put("simulated", metric.isSimulated());
        payload.put("utilizationPct", capacity.utilizationPct());
        payload.put("crowdingLevel", capacity.getCrowdingLevel().name());
        publisher.publishVisitorMetric(payload);
        if (capacity.utilizationPct() >= capacity.getThresholdPct()) {
            Map<String, Object> alert = new LinkedHashMap<>(payload);
            alert.put("alert", "CAPACITY_THRESHOLD_EXCEEDED");
            alert.put("thresholdPct", capacity.getThresholdPct());
            publisher.publishCapacityAlert(alert);
        }
        return toDto(metric);
    }

    @Transactional(readOnly = true)
    public List<AnalyticsDtos.VisitorMetricDto> visitors(Long destinationId, LocalDate from, LocalDate to) {
        return visitorMetricRepository.findByDestinationIdAndMetricDateBetweenOrderByMetricDateAsc(
                        destinationId, from, to)
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public AnalyticsDtos.DestinationVisitorSummary destinationSummary(Long destinationId, int days) {
        Destination destination = destinationRepository.findById(destinationId)
                .orElseThrow(() -> new ResourceNotFoundException("Destination", destinationId));
        LocalDate to = LocalDate.now();
        LocalDate from = to.minusDays(Math.max(days, 1));
        List<VisitorMetric> metrics = visitorMetricRepository
                .findByDestinationIdAndMetricDateBetweenOrderByMetricDateAsc(destinationId, from, to);
        List<AnalyticsDtos.TrendPoint> trend = metrics.stream()
                .map(m -> new AnalyticsDtos.TrendPoint(m.getMetricDate(), m.getVisitorCount(), m.isSimulated()))
                .toList();
        long total = visitorMetricRepository.totalVisitorsForDestination(destinationId);
        return new AnalyticsDtos.DestinationVisitorSummary(
                destination.getId(), destination.getName(), total, trend);
    }

    @Transactional(readOnly = true)
    public List<AnalyticsDtos.CapacityDto> capacities() {
        return capacityRepository.findAllByOrderByCurrentOccupancyDesc().stream().map(this::toCapacityDto).toList();
    }

    @Transactional(readOnly = true)
    public AnalyticsDtos.CapacityDto capacityFor(Long destinationId) {
        return capacityRepository.findByDestinationId(destinationId)
                .map(this::toCapacityDto)
                .orElseThrow(() -> new ResourceNotFoundException("DestinationCapacity", destinationId));
    }

    @Transactional(readOnly = true)
    public List<AnalyticsDtos.SustainabilityDto> sustainabilityLatest() {
        Map<Long, SustainabilityMetric> latestByDestination = new LinkedHashMap<>();
        for (SustainabilityMetric metric : sustainabilityRepository.findAllByOrderByMetricDateDesc()) {
            latestByDestination.putIfAbsent(metric.getDestination().getId(), metric);
        }
        return latestByDestination.values().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<AnalyticsDtos.SustainabilityDto> sustainabilityHistory(Long destinationId) {
        return sustainabilityRepository.findByDestinationIdOrderByMetricDateDesc(destinationId)
                .stream().map(this::toDto).toList();
    }

    @Transactional
    public AnalyticsDtos.SustainabilityDto ingestSustainability(AnalyticsDtos.IngestSustainabilityRequest request) {
        Destination destination = destinationRepository.findById(request.destinationId())
                .orElseThrow(() -> new ResourceNotFoundException("Destination", request.destinationId()));
        SustainabilityMetric metric = SustainabilityMetric.builder()
                .destination(destination)
                .metricDate(request.metricDate())
                .visitorDistributionIndex(request.visitorDistributionIndex())
                .capacityUtilizationPct(request.capacityUtilizationPct())
                .seasonalPressureIndex(request.seasonalPressureIndex())
                .publicFacilityUtilizationPct(request.publicFacilityUtilizationPct())
                .localBusinessParticipationPct(request.localBusinessParticipationPct())
                .estimated(request.estimated() == null || request.estimated())
                .notes(request.notes())
                .build();
        sustainabilityRepository.save(metric);
        return toDto(metric);
    }

    @Transactional(readOnly = true)
    public long totalVisitors() {
        return visitorMetricRepository.totalVisitors();
    }

    private CrowdingLevel crowdingLevel(double utilizationPct) {
        if (utilizationPct < 40) {
            return CrowdingLevel.LOW;
        }
        if (utilizationPct < 70) {
            return CrowdingLevel.MODERATE;
        }
        if (utilizationPct < 90) {
            return CrowdingLevel.HIGH;
        }
        return CrowdingLevel.CRITICAL;
    }

    private AnalyticsDtos.VisitorMetricDto toDto(VisitorMetric m) {
        return new AnalyticsDtos.VisitorMetricDto(m.getId(), m.getDestination().getId(),
                m.getDestination().getName(), m.getMetricDate(), m.getVisitorCount(),
                m.isSimulated(), m.getSource(), m.getOccupancyEstimate());
    }

    private AnalyticsDtos.CapacityDto toCapacityDto(DestinationCapacity c) {
        double utilization = c.utilizationPct();
        return new AnalyticsDtos.CapacityDto(
                c.getDestination().getId(), c.getDestination().getName(),
                c.getDailyCapacity(), c.getCurrentOccupancy(), utilization,
                c.getCrowdingLevel(), c.getThresholdPct(),
                utilization >= c.getThresholdPct(), c.getUpdatedAt());
    }

    private AnalyticsDtos.SustainabilityDto toDto(SustainabilityMetric m) {
        return new AnalyticsDtos.SustainabilityDto(
                m.getId(), m.getDestination().getId(), m.getDestination().getName(), m.getMetricDate(),
                m.getVisitorDistributionIndex(), m.getCapacityUtilizationPct(), m.getSeasonalPressureIndex(),
                m.getPublicFacilityUtilizationPct(), m.getLocalBusinessParticipationPct(),
                m.isEstimated(), m.getNotes());
    }

    public static List<AnalyticsDtos.TrendPoint> emptyTrend() {
        return new ArrayList<>();
    }
}
