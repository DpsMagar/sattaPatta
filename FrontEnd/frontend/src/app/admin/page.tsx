"use client";

import { useEffect, useState } from "react";
import StatsGrid from "@/src/components/admin/StatsGrid";
import RecentOrdersTable from "@/src/components/admin/RecentOrdersTable";
import AddProductModal from "@/src/components/admin/addProductModal";
import { apiFetch } from "@/src/lib/api";
import type { DashboardOverview } from "@/src/lib/types";

export default function AdminDashboardPage() {
    const [isModalOpen, setIsModalOpen] = useState(false);
    const [isLoading, setIsLoading] = useState(true);
    const [dashboard, setDashboard] = useState<DashboardOverview | null>(null);
    const [error, setError] = useState<string | null>(null);

    const loadDashboard = async () => {
        setIsLoading(true);
        setError(null);
        try {
            const res = await apiFetch("/admin/dashboard/overview");
            const payload = await res.json();
            setDashboard(payload);
        } catch (error) {
            console.error("Unable to load dashboard", error);
            setError("Unable to load latest metrics right now.");
        } finally {
            setIsLoading(false);
        }
    };

    useEffect(() => {
        loadDashboard();
    }, []);

    return (
        <>
            <div className="page-header">
                <div>
                    <p className="eyebrow">Admin</p>
                    <h1>Dashboard</h1>
                    <p className="muted">Quick view of sales, inventory, and recent orders.</p>
                    {error && <p className="muted" style={{ color: "#b91c1c" }}>{error}</p>}
                </div>
                <div className="header-actions">
                    <button className="ghost-btn" onClick={loadDashboard}>Refresh</button>
                    <button className="accent-btn" onClick={() => setIsModalOpen(true)}>Add product</button>
                </div>
            </div>

            <section className="panel">
                <div className="panel-header">
                    <div>
                        <p className="eyebrow">Overview</p>
                        <h2>Key metrics</h2>
                    </div>
                </div>
                <StatsGrid summary={dashboard?.summary} trend={dashboard?.revenueTrend} loading={isLoading} />
            </section>

            <section className="panel">
                <div className="panel-header">
                    <div>
                        <p className="eyebrow">Recent</p>
                        <h2>Latest orders</h2>
                    </div>
                </div>
                <RecentOrdersTable orders={dashboard?.recentOrders ?? []} loading={isLoading} />
            </section>

            <AddProductModal
                isOpen={isModalOpen}
                onClose={() => setIsModalOpen(false)}
                onCreated={loadDashboard}
            />
        </>
    );
}
