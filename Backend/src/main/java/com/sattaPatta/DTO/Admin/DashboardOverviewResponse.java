package com.sattaPatta.DTO.Admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardOverviewResponse {
    private DashboardSummary summary;
    private List<TrendPoint> revenueTrend;
    private List<TopCategory> topCategories;
    private List<RecentOrder> recentOrders;
    private List<ActivityItem> activityTimeline;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DashboardSummary {
        private long totalProducts;
        private long liveListings;
        private long pendingOrders;
        private long weeklyRevenue;
        private double averageOrderValue;
        private long activeSellers;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TrendPoint {
        private String label;
        private double value;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopCategory {
        private String name;
        private long listings;
        private double contribution;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecentOrder {
        private String orderNumber;
        private String customerName;
        private double total;
        private double marketplaceFee;
        private String status;
        private LocalDateTime orderedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ActivityItem {
        private String time;
        private String title;
        private String description;
        private String status;
    }
}

