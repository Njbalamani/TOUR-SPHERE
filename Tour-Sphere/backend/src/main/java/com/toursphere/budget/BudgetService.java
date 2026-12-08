package com.toursphere.budget;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class BudgetService {

    public BudgetDtos.BudgetResponse estimate(BudgetDtos.BudgetRequest r) {
        int travelers = Math.max(1, r.travelers());
        int days = Math.max(1, r.days());
        int nights = r.nights() == null ? Math.max(0, days - 1) : Math.max(0, r.nights());
        String currency = (r.currency() == null || r.currency().isBlank()) ? "USD" : r.currency().trim().toUpperCase();

        BigDecimal accommodationPerNight = nz(r.accommodationPerNight(), 120);
        BigDecimal transport = nz(r.transportTotal(), 150);
        BigDecimal foodPerPersonPerDay = nz(r.foodPerPersonPerDay(), 45);
        BigDecimal activities = nz(r.activitiesTotal(), 100);
        BigDecimal fees = nz(r.feesTotal(), 40);
        BigDecimal extras = nz(r.extrasTotal(), 60);

        BigDecimal accommodation = accommodationPerNight.multiply(BigDecimal.valueOf(nights));
        BigDecimal food = foodPerPersonPerDay.multiply(BigDecimal.valueOf((long) travelers * days));

        BigDecimal total = accommodation.add(transport).add(food).add(activities).add(fees).add(extras);
        BigDecimal perPerson = total.divide(BigDecimal.valueOf(travelers), 2, RoundingMode.HALF_UP);

        List<BudgetDtos.LineItem> breakdown = List.of(
                new BudgetDtos.LineItem("Accommodation", scale(accommodation), "per-night rate x " + nights + " night(s)"),
                new BudgetDtos.LineItem("Transportation", scale(transport), "total for the trip"),
                new BudgetDtos.LineItem("Food", scale(food), travelers + " traveler(s) x " + days + " day(s)"),
                new BudgetDtos.LineItem("Activities", scale(activities), "tours/experiences total"),
                new BudgetDtos.LineItem("Entrance fees", scale(fees), "attractions/parks total"),
                new BudgetDtos.LineItem("Additional expenses", scale(extras), "insurance, shopping, misc")
        );

        return new BudgetDtos.BudgetResponse(
                travelers, days, nights, currency,
                scale(accommodation), scale(transport), scale(food), scale(activities), scale(fees), scale(extras),
                scale(total), perPerson, breakdown,
                "Estimate calculated from configurable inputs (defaults applied where values were omitted). Not a booking quote."
        );
    }

    private static BigDecimal nz(BigDecimal value, double def) {
        return value == null ? BigDecimal.valueOf(def) : value;
    }

    private static BigDecimal scale(BigDecimal v) {
        return v.setScale(2, RoundingMode.HALF_UP);
    }
}
