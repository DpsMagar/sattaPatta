"use client";

import { useState } from "react";
import StatsGrid from "@/src/components/admin/StatsGrid";
import RecentOrdersTable from "@/src/components/admin/RecentOrdersTable";
import AddProductModal from "@/src/components/admin/addProductModal";


export default function AdminDashboardPage() {
    const [isModalOpen, setIsModalOpen] = useState(false);

    return (
        <>
            <h1 >Admin Dashboard</h1>
            <StatsGrid />
            <RecentOrdersTable />

            <AddProductModal
                isOpen={isModalOpen}
                onClose={() => setIsModalOpen(false)}
            />
        </>
    );
}
