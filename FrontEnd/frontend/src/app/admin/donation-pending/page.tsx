import DonationAdminPage from "@/src/components/admin/donations/DonationAdminPage";

export default function DonationPendingPage() {
    return (
        <DonationAdminPage
            title="Donation Pending"
            description="Collected donations waiting for sorting, reward confirmation, or final completion."
            status="DONATION_PENDING"
        />
    );
}
