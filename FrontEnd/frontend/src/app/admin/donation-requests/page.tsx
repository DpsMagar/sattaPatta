import DonationAdminPage from "@/src/components/admin/donations/DonationAdminPage";

export default function DonationRequestsPage() {
    return (
        <DonationAdminPage
            title="Donation Request"
            description="New clothing donation requests waiting for admin review."
            status="REQUESTED"
        />
    );
}
