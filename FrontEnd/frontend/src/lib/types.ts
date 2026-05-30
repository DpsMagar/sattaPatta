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
    listingType: "SELL" | "DONATE" | "RECYCLE";
    price: number;
    status: string;
    createdAt: string;
    verificationNotes?: string | null;
    reviewedBy?: string | null;
    reviewedAt?: string | null;
    listingTokenCost?: number | null;
    promoTokensUsed?: number | null;
    walletTokensUsed?: number | null;
    listingChargeAppliedAt?: string | null;
};

export type AdminPromoCode = {
    id: number;
    code: string;
    title: string;
    description?: string | null;
    image?: string | null;
    promoType: "FREE_LISTING" | "TOKEN_CREDIT";
    tokenValue?: number | null;
    freeListingCount?: number | null;
    totalQuantity?: number | null;
    collectedCount: number;
    remainingQuantity?: number | null;
    perUserLimit: number;
    active: boolean;
    validFrom?: string | null;
    validUntil?: string | null;
    totalIssuedTokens: number;
    totalRemainingTokens: number;
    totalUsedTokens: number;
    totalIssuedFreeListings: number;
    totalRemainingFreeListings: number;
    totalUsedFreeListings: number;
    createdBy?: string | null;
    createdAt: string;
};

export type AdminPromoReportClaimRow = {
    claimId: number;
    code: string;
    title: string;
    promoType: "FREE_LISTING" | "TOKEN_CREDIT";
    userName: string;
    claimedTokens: number;
    remainingTokens: number;
    claimedFreeListings: number;
    remainingFreeListings: number;
    status: string;
    expiresAt?: string | null;
    claimedAt: string;
};

export type AdminPromoReport = {
    totalCodes: number;
    activeCodes: number;
    totalClaims: number;
    totalIssuedTokens: number;
    totalRemainingTokens: number;
    totalUsedTokens: number;
    totalIssuedFreeListings: number;
    totalRemainingFreeListings: number;
    totalUsedFreeListings: number;
    recentClaims: AdminPromoReportClaimRow[];
};

export type AdminOrder = {
    id: number;
    buyer: string;
    seller: string;
    listingType: "SELL" | "DONATE" | "RECYCLE";
    itemTitle?: string | null;
    primaryImage?: string | null;
    secondaryImage?: string | null;
    totalAmount: number;
    paymentMethod: string;
    paymentStatus: string;
    orderStatus: string;
    adminNotes?: string | null;
    customerCancellationReason?: string | null;
    cancellationRequested?: boolean;
    cancellationApproved?: boolean;
    refundProcessed?: boolean;
    refundAmount?: number;
    orderedAt: string;
};

export type AdminTokenReport = {
    id: number;
    buyer: string;
    totalAmount: number;
    tokenCount: number;
    paymentMethod: string;
    paymentStatus: string;
    orderedAt: string;
};

export type AdminDonation = {
    id: number;
    donorName: string;
    donorPhone?: string | null;
    itemCount: number;
    itemDescription: string;
    needsWashing: boolean;
    hasShoesOrAccessories: boolean;
    collectionImage?: string | null;
    contactName?: string | null;
    contactPhone?: string | null;
    pickupAddress?: string | null;
    pickupCity?: string | null;
    pickupArea?: string | null;
    pickupLandmark?: string | null;
    preferredPickupDate?: string | null;
    preferredPickupWindow?: string | null;
    donationNotes?: string | null;
    adminNotes?: string | null;
    status: DonationStatus;
    reward?: number | null;
    requestedAt: string;
    updatedAt?: string | null;
};

export type DonationStatus = "REQUESTED" | "PICKUP_PENDING" | "DONATION_PENDING" | "COMPLETED" | "REJECTED";

export type AdminRecycle = {
    id: number;
    itemId?: number | null;
    recyclerName: string;
    recyclerPhone?: string | null;
    title: string;
    description?: string | null;
    primaryImage?: string | null;
    secondaryImage?: string | null;
    itemCount?: number | null;
    approximateWeightKg?: number | null;
    itemCondition?: string | null;
    notes?: string | null;
    adminNotes?: string | null;
    status: RecycleStatus;
    creditsAwarded?: number | null;
    requestedAt: string;
    updatedAt?: string | null;
};

export type RecycleStatus = "REQUESTED" | "PICKUP_PENDING" | "RECYCLING_PENDING" | "COMPLETED" | "REJECTED" | "CANCELLED";

export type AdminRecycleReport = {
    totalRequests: number;
    requested: number;
    pickupPending: number;
    recyclingPending: number;
    completed: number;
    rejected: number;
    totalItems: number;
    totalWeightKg: number;
    estimatedCredits: number;
    recentRecycling: AdminRecycle[];
};

export type AdminDonationReport = {
    totalRequests: number;
    requested: number;
    pickupPending: number;
    donationPending: number;
    completed: number;
    rejected: number;
    totalItems: number;
    washingNeeded: number;
    estimatedRewards: number;
    recentDonations: AdminDonation[];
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
export type OrderAction = "COMPLETE" | "REFUND" | "APPROVE_CANCELLATION" | "REJECT_CANCELLATION" | "PROCESS_REFUND";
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
    contactPhonePrimary: string;
    contactPhoneSecondary: string;
    contactAddress: string;
    facebookUrl: string;
    instagramUrl: string;
    tiktokUrl: string;
};

export type HeroSetup = {
    landingImageOne?: string | null;
    landingImageTwo?: string | null;
    landingHeadingOne: string;
    landingSubHeadingOne: string;
    landingHeadingTwo: string;
    landingSubHeadingTwo: string;
};

export type HeroSetupRequest = {
    landingImageOne?: File | null;
    landingImageTwo?: File | null;
    landingHeadingOne: string;
    landingSubHeadingOne: string;
    landingHeadingTwo: string;
    landingSubHeadingTwo: string;
};

export type HeroSetupTwoItem = {
    id: number;
    displayOrder: number;
    header: string;
    subHeader: string;
    image?: string | null;
};

export type HeroSetupTwo = {
    items: HeroSetupTwoItem[];
};

export type HeroSetupTwoRequestItem = {
    id: number;
    displayOrder: number;
    header: string;
    subHeader: string;
};

export type HeroSetupTwoRequest = {
    items: HeroSetupTwoRequestItem[];
};

export type AboutSetup = {
    storyTitle: string;
    storyParagraphOne: string;
    storyParagraphTwo: string;
    storyParagraphThree: string;
    storyImage?: string | null;
    missionTitle: string;
    missionParagraph: string;
    missionQuote: string;
    missionQuoteAuthor: string;
    missionImage?: string | null;
};

export type AboutSetupRequest = {
    storyTitle: string;
    storyParagraphOne: string;
    storyParagraphTwo: string;
    storyParagraphThree: string;
    storyImage?: File | null;
    missionTitle: string;
    missionParagraph: string;
    missionQuote: string;
    missionQuoteAuthor: string;
    missionImage?: File | null;
};

export type BlogPostItem = {
    id?: number | null;
    title: string;
    excerpt: string;
    category: string;
    author: string;
    publishDate: string;
    commentsLabel: string;
    image?: string | null;
    detailParagraphOne: string;
    detailQuote: string;
    detailParagraphTwo: string;
    detailParagraphThree: string;
    tags: string;
    displayOrder?: number | null;
};

export type BlogPostsResponse = {
    posts: BlogPostItem[];
};
