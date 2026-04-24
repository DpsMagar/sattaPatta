import DonationAdminPage from "@/src/components/admin/donations/DonationAdminPage";

export default function DonationReportPage() {
    return (
        <DonationAdminPage
            title="Donation Report"
            description="Overview of donation request volume, workflow status, item counts, and estimated rewards."
            report
        />
    );
}
