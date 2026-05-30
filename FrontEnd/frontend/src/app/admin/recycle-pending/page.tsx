import RecycleAdminPage from "@/src/components/admin/recycling/RecycleAdminPage";

export default function RecyclePendingPage() {
    return (
        <RecycleAdminPage
            title="Recycle Pending"
            description="Collected recycle requests waiting for sorting, credit confirmation, and completion."
            status="RECYCLING_PENDING"
        />
    );
}
