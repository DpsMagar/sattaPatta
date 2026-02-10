export type DashboardSummary = {
    totalProducts: number;
    liveListings: number;
    pendingOrders: number;
    weeklyRevenue: number;
    averageOrderValue: number;
    activeSellers: number;
};

export type TrendPoint = {
    label: string;
    value: number;
};

export type TopCategory = {
    name: string;
    listings: number;
    contribution: number;
};

export type RecentOrder = {
    orderNumber: string;
    customerName: string;
    total: number;
    marketplaceFee: number;
    status: string;
    orderedAt: string;
};

export type ActivityItem = {
    time: string;
    title: string;
    description: string;
    status: string;
};

export type DashboardOverview = {
    summary: DashboardSummary;
    revenueTrend: TrendPoint[];
    topCategories: TopCategory[];
    recentOrders: RecentOrder[];
    activityTimeline: ActivityItem[];
};
