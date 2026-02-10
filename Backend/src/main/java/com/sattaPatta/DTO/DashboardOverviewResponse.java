package com.sattaPatta.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardOverviewResponse(
        Summary summary,
        List<TrendPoint> revenueTrend,
        List<TopCategory> topCategories,
        List<RecentOrderDto> recentOrders,
        List<ActivityItem> activityTimeline
) {

    public record Summary(
            long totalProducts,
            long liveListings,
            long pendingOrders,
            BigDecimal weeklyRevenue,
            BigDecimal averageOrderValue,
            int activeSellers
    ) {
    }

    public record TrendPoint(
            String label,
            BigDecimal value
    ) {
    }

    public record TopCategory(
            String name,
            long listings,
            BigDecimal contribution
    ) {
    }

    public record ActivityItem(
            String time,
            String title,
            String description,
            String status
    ) {
    }
}
