package com.toursphere.budget;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public final class BudgetDtos {
    private BudgetDtos() {}

    public record BudgetRequest(
            @NotNull @Min(1) Integer travelers,
            @NotNull @Min(1) Integer days,
            @Min(0) Integer nights,
            @Min(0) BigDecimal accommodationPerNight,
            @Min(0) BigDecimal transportTotal,
            @Min(0) BigDecimal foodPerPersonPerDay,
            @Min(0) BigDecimal activitiesTotal,
            @Min(0) BigDecimal feesTotal,
            @Min(0) BigDecimal extrasTotal,
            String currency
    ) {}

    public record LineItem(String category, BigDecimal amount, String note) {}

    public record BudgetResponse(
            int travelers,
            int days,
            int nights,
            String currency,
            BigDecimal accommodation,
            BigDecimal transportation,
            BigDecimal food,
            BigDecimal activities,
            BigDecimal entranceFees,
            BigDecimal extras,
            BigDecimal total,
            BigDecimal perPerson,
            java.util.List<LineItem> breakdown,
            String note
    ) {}
}
