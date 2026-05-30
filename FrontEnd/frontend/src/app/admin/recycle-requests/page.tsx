import RecycleAdminPage from "@/src/components/admin/recycling/RecycleAdminPage";

export default function RecycleRequestsPage() {
    return (
        <RecycleAdminPage
            title="Recycle Requests"
            description="New clothing recycle requests waiting for admin review."
            status="REQUESTED"
        />
    );
}
