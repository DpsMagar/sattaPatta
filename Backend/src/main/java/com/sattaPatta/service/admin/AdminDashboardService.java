package com.sattaPatta.service.admin;

import com.sattaPatta.DTO.Admin.DashboardOverviewResponse;
import com.sattaPatta.Enums.ItemStatus;
import com.sattaPatta.Enums.ItemType;
import com.sattaPatta.Enums.TransactionStatus;
import com.sattaPatta.Models.Item;
import com.sattaPatta.Models.Transaction;
import com.sattaPatta.Repositories.ItemRepository;
import com.sattaPatta.Repositories.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private static final EnumSet<TransactionStatus> COMPLETED_STATUSES =
            EnumSet.of(TransactionStatus.SUCCESS, TransactionStatus.PAID);
    private static final EnumSet<TransactionStatus> OPEN_STATUSES =
            EnumSet.of(TransactionStatus.PENDING, TransactionStatus.REQUESTED);

    private final ItemRepository itemRepository;
    private final TransactionRepository transactionRepository;

    @Transactional(readOnly = true)
    public DashboardOverviewResponse getOverview() {
        DashboardOverviewResponse.DashboardSummary summary = buildSummary();
        List<DashboardOverviewResponse.TrendPoint> trend = buildRevenueTrend();
        List<DashboardOverviewResponse.TopCategory> categories = buildTopCategories();
        List<DashboardOverviewResponse.RecentOrder> recentOrders = buildRecentOrders();
        List<DashboardOverviewResponse.ActivityItem> activityTimeline = buildActivityTimeline();

        return DashboardOverviewResponse.builder()
                .summary(summary)
                .revenueTrend(trend)
                .topCategories(categories)
                .recentOrders(recentOrders)
                .activityTimeline(activityTimeline)
                .build();
    }

    private DashboardOverviewResponse.DashboardSummary buildSummary() {
        long totalProducts = itemRepository.countByIsDeletedFalse();
        long liveListings = itemRepository.countByStatusAndIsDeletedFalse(ItemStatus.VERIFIED);
        long pendingOrders = transactionRepository.countByStatusIn(OPEN_STATUSES);

        LocalDateTime oneWeekAgo = LocalDateTime.now().minusDays(7);
        long weeklyRevenue = transactionRepository.sumAmountSince(oneWeekAgo, COMPLETED_STATUSES);

        long completedOrders = transactionRepository.countByStatusIn(COMPLETED_STATUSES);
        double averageOrderValue = completedOrders == 0 ? 0 : (double) weeklyRevenue / completedOrders;
        long activeSellers = itemRepository.countDistinctSellersByStatus(ItemStatus.VERIFIED);

        return DashboardOverviewResponse.DashboardSummary.builder()
                .totalProducts(totalProducts)
                .liveListings(liveListings)
                .pendingOrders(pendingOrders)
                .weeklyRevenue(weeklyRevenue)
                .averageOrderValue(averageOrderValue)
                .activeSellers(activeSellers)
                .build();
    }

    private List<DashboardOverviewResponse.TrendPoint> buildRevenueTrend() {
        YearMonth startMonth = YearMonth.now().minusMonths(5);
        LocalDateTime since = startMonth.atDay(1).atStartOfDay();

        Map<YearMonth, Double> totals = new LinkedHashMap<>();
        for (int i = 0; i < 6; i++) {
            YearMonth ym = startMonth.plusMonths(i);
            totals.put(ym, 0d);
        }

        transactionRepository.findByCreatedAtGreaterThanEqualOrderByCreatedAtAsc(since).stream()
                .filter(tx -> COMPLETED_STATUSES.contains(tx.getStatus()))
                .forEach(tx -> {
                    YearMonth month = YearMonth.from(tx.getCreatedAt());
                    if (totals.containsKey(month)) {
                        totals.merge(month, resolveAmount(tx), Double::sum);
                    }
                });

        return totals.entrySet().stream()
                .map(entry -> DashboardOverviewResponse.TrendPoint.builder()
                        .label(entry.getKey().getMonth().name().substring(0, 3))
                        .value(entry.getValue())
                        .build())
                .collect(Collectors.toList());
    }

    private List<DashboardOverviewResponse.TopCategory> buildTopCategories() {
        List<Item> verifiedItems = itemRepository.findByStatusAndIsDeletedFalse(ItemStatus.VERIFIED);
        long total = Math.max(verifiedItems.size(), 1);

        return verifiedItems.stream()
                .collect(Collectors.groupingBy(
                        item -> item.getCategory() == null ? "Uncategorized" : item.getCategory(),
                        Collectors.counting()
                ))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(4)
                .map(entry -> DashboardOverviewResponse.TopCategory.builder()
                        .name(entry.getKey())
                        .listings(entry.getValue())
                        .contribution(entry.getValue() / (double) total)
                        .build())
                .collect(Collectors.toList());
    }

    private List<DashboardOverviewResponse.RecentOrder> buildRecentOrders() {
        return transactionRepository.findTop8ByOrderByCreatedAtDesc().stream()
                .map(tx -> DashboardOverviewResponse.RecentOrder.builder()
                        .orderNumber("ORD-" + tx.getId())
                        .customerName(tx.getBuyer() != null ? tx.getBuyer().getUsername() : "Guest")
                        .total(resolveAmount(tx))
                        .marketplaceFee(Math.round(resolveAmount(tx) * 0.08 * 100.0) / 100.0)
                        .status(tx.getStatus() != null ? tx.getStatus().name() : "PENDING")
                        .orderedAt(tx.getCreatedAt())
                        .build())
                .limit(5)
                .collect(Collectors.toList());
    }

    private List<DashboardOverviewResponse.ActivityItem> buildActivityTimeline() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM d, h:mm a", Locale.ENGLISH);
        List<ActivityEntry> entries = new ArrayList<>();

        transactionRepository.findTop8ByOrderByCreatedAtDesc().forEach(tx -> {
            String title = "Order #" + tx.getId();
            String description = tx.getBuyer() != null
                    ? tx.getBuyer().getUsername() + " purchased " + resolveItemTitle(tx.getItem())
                    : "Guest checkout";
            entries.add(new ActivityEntry(
                    tx.getCreatedAt(),
                    title,
                    description,
                    tx.getStatus() != null ? tx.getStatus().name() : "PENDING"
            ));
        });

        itemRepository.findTop10ByIsDeletedFalseOrderByCreatedAtDesc().forEach(item -> {
            String status = item.getStatus() != null ? item.getStatus().name() : ItemStatus.PENDING_VERIFICATION.name();
            String title = item.getTitle() != null ? item.getTitle() : "New listing";
            String desc = (item.getUser() != null ? item.getUser().getUsername() : "Seller") +
                    " listed a " + (item.getItemType() == ItemType.DONATE ? "donation" : "sale") + " item";
            entries.add(new ActivityEntry(item.getCreatedAt(), title, desc, status));
        });

        return entries.stream()
                .filter(entry -> entry.timestamp() != null)
                .sorted(Comparator.comparing(ActivityEntry::timestamp).reversed())
                .limit(8)
                .map(entry -> DashboardOverviewResponse.ActivityItem.builder()
                        .title(entry.title())
                        .description(entry.description())
                        .status(entry.status())
                        .time(entry.timestamp().format(formatter))
                        .build())
                .collect(Collectors.toList());
    }

    private String resolveItemTitle(Item item) {
        if (item == null) {
            return "an item";
        }
        return item.getTitle() != null ? item.getTitle() : "an item";
    }

    private double resolveAmount(Transaction transaction) {
        return transaction.getAmount() != null ? transaction.getAmount() : 0;
    }

    private record ActivityEntry(LocalDateTime timestamp, String title, String description, String status) {
    }
}
