package com.toursphere.dashboard;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Dashboard", description = "Tourism intelligence overview computed from live database queries")
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @Operation(summary = "Tourism intelligence overview")
    @PreAuthorize("hasAnyRole('TOURISM_AUTHORITY','DESTINATION_MANAGER','ADMIN')")
    @GetMapping("/overview")
    public DashboardDtos.Overview overview() {
        return dashboardService.overview();
    }
}
