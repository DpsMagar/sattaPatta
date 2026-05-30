import RecycleAdminPage from "@/src/components/admin/recycling/RecycleAdminPage";

export default function RecycleReportPage() {
    return (
        <RecycleAdminPage
            title="Recycle Report"
            description="Overview of recycle request volume, workflow status, weight, and token credits."
            report
        />
    );
}
