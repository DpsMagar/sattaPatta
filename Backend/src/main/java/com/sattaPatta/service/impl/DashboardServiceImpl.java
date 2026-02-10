package com.sattaPatta.service.impl;

import com.sattaPatta.dto.DashboardOverviewResponse;
import com.sattaPatta.dto.RecentOrderDto;
import com.sattaPatta.enums.OrderStatus;
import com.sattaPatta.repository.CustomerOrderRepository;
import com.sattaPatta.repository.ProductRepository;
import com.sattaPatta.service.DashboardService;
import com.sattaPatta.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final ProductRepository productRepository;
    private final CustomerOrderRepository customerOrderRepository;
    private final OrderService orderService;

    public DashboardServiceImpl(
            ProductRepository productRepository,
            CustomerOrderRepository customerOrderRepository,
            OrderService orderService
    ) {
        this.productRepository = productRepository;
        this.customerOrderRepository = customerOrderRepository;
        this.orderService = orderService;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardOverviewResponse overview() {
        long totalProducts = productRepository.count();
        long liveListings = productRepository.countByStatus("LIVE");
        long pendingOrders = customerOrderRepository.countByStatus(OrderStatus.PENDING);

        List<RecentOrderDto> recentOrders = orderService.recentOrders(6);

        BigDecimal weeklyRevenue = recentOrders.stream()
                .map(RecentOrderDto::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal averageOrderValue = recentOrders.isEmpty()
                ? BigDecimal.ZERO
                : weeklyRevenue.divide(BigDecimal.valueOf(recentOrders.size()), 2, RoundingMode.HALF_UP);

        DashboardOverviewResponse.Summary summary = new DashboardOverviewResponse.Summary(
                totalProducts,
                liveListings,
                pendingOrders,
                weeklyRevenue,
                averageOrderValue,
                Math.toIntExact(Math.max(10, liveListings / 2))
        );

        List<DashboardOverviewResponse.TrendPoint> trendPoints = buildTrendPoints();
        List<DashboardOverviewResponse.TopCategory> topCategories = buildTopCategories();
        List<DashboardOverviewResponse.ActivityItem> timeline = buildActivityTimeline(recentOrders);

        return new DashboardOverviewResponse(
                summary,
                trendPoints,
                topCategories,
                recentOrders,
                timeline
        );
    }

    private List<DashboardOverviewResponse.TrendPoint> buildTrendPoints() {
        Instant now = Instant.now();
        Map<String, BigDecimal> revenueByMonth = new LinkedHashMap<>();

        for (int i = 5; i >= 0; i--) {
            Instant monthInstant = now.minus(i, ChronoUnit.MONTHS);
            String label = monthInstant.atZone(ZoneId.systemDefault())
                    .getMonth()
                    .getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            revenueByMonth.put(label, BigDecimal.ZERO);
        }

        customerOrderRepository.findAll().forEach(order -> {
            if (order.getOrderedAt() == null) {
                return;
            }
            String label = order.getOrderedAt()
                    .atZone(ZoneId.systemDefault())
                    .getMonth()
                    .getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            if (revenueByMonth.containsKey(label)) {
                revenueByMonth.put(label, revenueByMonth.get(label).add(order.getTotal()));
            }
        });

        return revenueByMonth.entrySet().stream()
                .map(entry -> new DashboardOverviewResponse.TrendPoint(entry.getKey(), entry.getValue()))
                .toList();
    }

    private List<DashboardOverviewResponse.TopCategory> buildTopCategories() {
        Map<String, Long> categoryCount = new HashMap<>();
        productRepository.findAll()
                .forEach(product -> categoryCount.merge(product.getCategory(), 1L, Long::sum));

        long total = categoryCount.values().stream().mapToLong(Long::longValue).sum();
        if (total == 0) {
            return List.of(
                    new DashboardOverviewResponse.TopCategory("Jackets", 24, new BigDecimal("0.32")),
                    new DashboardOverviewResponse.TopCategory("Denim", 18, new BigDecimal("0.24")),
                    new DashboardOverviewResponse.TopCategory("Accessories", 12, new BigDecimal("0.16"))
            );
        }

        return categoryCount.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(3)
                .map(entry -> new DashboardOverviewResponse.TopCategory(
                        entry.getKey(),
                        entry.getValue(),
                        BigDecimal.valueOf((double) entry.getValue() / (double) total)
                                .setScale(2, RoundingMode.HALF_UP)
                ))
                .toList();
    }

    private List<DashboardOverviewResponse.ActivityItem> buildActivityTimeline(List<RecentOrderDto> recentOrders) {
        List<DashboardOverviewResponse.ActivityItem> timeline = new ArrayList<>();
        recentOrders.forEach(order -> timeline.add(
                new DashboardOverviewResponse.ActivityItem(
                        order.orderedAt().atZone(ZoneId.systemDefault()).toLocalTime().toString(),
                        "Order " + order.orderNumber(),
                        order.customerName() + " placed a " + order.status().name().toLowerCase(Locale.ENGLISH) + " order",
                        order.status().name()
                )
        ));

        if (timeline.isEmpty()) {
            timeline.add(new DashboardOverviewResponse.ActivityItem(
                    Instant.now().atZone(ZoneId.systemDefault()).toLocalTime().toString(),
                    "No orders yet",
                    "Create a product to start receiving orders",
                    "EMPTY"
            ));
        }

        return timeline;
    }
}
