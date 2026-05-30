import RecycleAdminPage from "@/src/components/admin/recycling/RecycleAdminPage";

export default function RecyclePickupPage() {
    return (
        <RecycleAdminPage
            title="Recycle Pickup"
            description="Approved recycle requests that need collection."
            status="PICKUP_PENDING"
        />
    );
}
