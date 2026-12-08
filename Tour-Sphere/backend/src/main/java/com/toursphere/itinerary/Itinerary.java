package com.toursphere.itinerary;

import com.toursphere.common.BaseEntity;
import com.toursphere.destination.Destination;
import com.toursphere.user.User;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "itineraries")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Itinerary extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 180)
    private String title;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_id")
    private Destination destination;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(length = 2000)
    private String notes;

    @Builder.Default
    @Column(name = "total_budget", precision = 12, scale = 2)
    private BigDecimal totalBudget = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "estimated_distance_km")
    private Double estimatedDistanceKm = 0.0;

    @Builder.Default
    @Column(name = "distance_approximate", nullable = false)
    private boolean distanceApproximate = true;

    @Builder.Default
    @Column(nullable = false)
    private boolean shared = false;

    @Column(name = "share_token", length = 64, unique = true)
    private String shareToken;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ItineraryStatus status;

    @Builder.Default
    @OneToMany(mappedBy = "itinerary", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ItineraryItem> items = new ArrayList<>();

    public void addItem(ItineraryItem item) {
        items.add(item);
        item.setItinerary(this);
    }
}
