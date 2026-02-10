package com.sattaPatta.controller;

import com.sattaPatta.dto.DashboardOverviewResponse;
import com.sattaPatta.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class MarketplaceAnalyticsController {

    private final DashboardService dashboardService;

    public MarketplaceAnalyticsController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/overview")
    public DashboardOverviewResponse overview() {
        return dashboardService.overview();
    }
}
