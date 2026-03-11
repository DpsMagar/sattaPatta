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

export type AdminProduct = {
    id: number;
    title: string;
    category: string;
    gender?: "MALE" | "FEMALE" | "UNISEX";
    primaryImage?: string | null;
    secondaryImage?: string | null;
    seller: string;
    listingType: "SELL" | "DONATE";
    price: number;
    status: string;
    createdAt: string;
};

export type AdminOrder = {
    id: number;
    buyer: string;
    seller: string;
    listingType: "SELL" | "DONATE";
    totalAmount: number;
    paymentMethod: string;
    paymentStatus: string;
    orderStatus: string;
    orderedAt: string;
};

export type AdminUser = {
    id: number;
    name: string;
    email: string;
    role: "USER" | "SELLER" | "ADMIN" | "SUPER_ADMIN";
    status: "ACTIVE" | "SUSPENDED" | "BANNED";
    tokens: number;
    registeredAt: string;
};

export type ProductAction = "APPROVE" | "REJECT";
export type OrderAction = "COMPLETE" | "REFUND";
export type UserStatusAction = "ACTIVATE" | "SUSPEND" | "BAN";

export type AdminSettings = {
    platformName: string;
    supportEmail: string;
    maintenanceMode: boolean;
    tokenPrice: number;
    tokensPerListing: number;
    boostCost: number;
    enableEsewa: boolean;
    enableKhalti: boolean;
    enableBankTransfer: boolean;
    defaultTimezone: string;
    logRetentionDays: number;
    emailErrorAlerts: boolean;
};

export type HeroSetup = {
    landingImageOne?: string | null;
    landingImageTwo?: string | null;
    landingHeadingOne: string;
    landingSubHeadingOne: string;
    landingHeadingTwo: string;
    landingSubHeadingTwo: string;
};

export type BlogSetup = {
    blogPostOneTitle: string;
    blogPostOneExcerpt: string;
    blogPostOneCategory: string;
    blogPostOneAuthor: string;
    blogPostOneDate: string;
    blogPostOneComments: string;
    blogPostOneImage?: string | null;
    blogPostTwoTitle: string;
    blogPostTwoExcerpt: string;
    blogPostTwoCategory: string;
    blogPostTwoAuthor: string;
    blogPostTwoDate: string;
    blogPostTwoComments: string;
    blogPostTwoImage?: string | null;
    blogPostThreeTitle: string;
    blogPostThreeExcerpt: string;
    blogPostThreeCategory: string;
    blogPostThreeAuthor: string;
    blogPostThreeDate: string;
    blogPostThreeComments: string;
    blogPostThreeImage?: string | null;
    blogCategories: string;
    blogTags: string;
};
