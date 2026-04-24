import DonationAdminPage from "@/src/components/admin/donations/DonationAdminPage";

export default function PickupPendingPage() {
    return (
        <DonationAdminPage
            title="Pickup Pending"
            description="Donation pickups that have been accepted and need collection."
            status="PICKUP_PENDING"
        />
    );
}
