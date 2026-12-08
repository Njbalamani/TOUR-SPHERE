package com.toursphere.budget;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Budget", description = "Configurable travel budget estimation")
@RestController
@RequestMapping("/api/budget")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @Operation(summary = "Calculate an estimated trip budget breakdown")
    @PostMapping("/estimate")
    public BudgetDtos.BudgetResponse estimate(@Valid @RequestBody BudgetDtos.BudgetRequest request) {
        return budgetService.estimate(request);
    }
}
