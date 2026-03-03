"use client";

import { useEffect, useMemo, useState } from "react";
import AddProductModal from "@/src/components/admin/addProductModal";
import { apiFetch } from "@/src/lib/api";
import type { DashboardOverview } from "@/src/lib/types";

const statusClassMap: Record<string, string> = {
    COMPLETED: "success",
    SUCCESS: "success",
    PAID: "success",
    PROCESSING: "warning",
    PENDING: "neutral",
    REQUESTED: "warning",
    CANCELLED: "danger",
    FAILED: "danger",
};

const formatCurrency = (value?: number) =>
    value === undefined ? "-" : `Rs. ${value.toLocaleString("en-IN")}`;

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
        } catch (loadError) {
            console.error("Unable to load dashboard", loadError);
            setError("Unable to load latest metrics right now.");
        } finally {
            setIsLoading(false);
        }
    };

    useEffect(() => {
        void loadDashboard();
    }, []);

    const summaryCards = useMemo(() => ([
        { label: "Total Products", value: dashboard?.summary?.totalProducts?.toLocaleString() ?? "--" },
        { label: "Live Listings", value: dashboard?.summary?.liveListings?.toLocaleString() ?? "--" },
        { label: "Pending Orders", value: dashboard?.summary?.pendingOrders?.toLocaleString() ?? "--" },
        { label: "Weekly Revenue", value: formatCurrency(dashboard?.summary?.weeklyRevenue) },
    ]), [dashboard]);

    return (
        <>
            <div className="panel-head">
                <div>
                    <h1>Transaction Details</h1>
                    <p className="panel-sub">Overview of marketplace operations, payments, and order flow.</p>
                </div>
                <div className="panel-tools">
                    <button className="ops-btn-line" onClick={loadDashboard}>Refresh</button>
                    <button className="ops-btn" onClick={() => setIsModalOpen(true)}>Add Product</button>
                </div>
            </div>

            {error && <div className="notice-error">{error}</div>}

            <section className="filter-strip">
                <div className="filter-grid">
                    <div className="filter-cell">
                        <label>Start Date</label>
                        <input type="date" />
                    </div>
                    <div className="filter-cell">
                        <label>End Date</label>
                        <input type="date" />
                    </div>
                    <div className="filter-cell">
                        <label>Payment Gateway</label>
                        <select defaultValue="">
                            <option value="">All gateways</option>
                            <option value="ESEWA">ESEWA</option>
                            <option value="KHALTI">KHALTI</option>
                            <option value="BANK">BANK</option>
                        </select>
                    </div>
                    <div className="filter-cell">
                        <label>Ticket / Order No.</label>
                        <input type="text" placeholder="Search" />
                    </div>
                    <div className="filter-cell">
                        <label>Status</label>
                        <select defaultValue="">
                            <option value="">Any status</option>
                            <option value="PENDING">Pending</option>
                            <option value="PAID">Paid</option>
                            <option value="FAILED">Failed</option>
                        </select>
                    </div>
                    <div className="filter-cell">
                        <label>Run</label>
                        <button type="button">Search</button>
                    </div>
                </div>
            </section>

            <section className="summary-grid">
                {summaryCards.map((card) => (
                    <article key={card.label} className="summary-card">
                        <strong>{isLoading ? "--" : card.value}</strong>
                        <p>{card.label}</p>
                    </article>
                ))}
            </section>

            <section className="ops-table-wrap">
                <table className="ops-table">
                    <thead>
                    <tr>
                        <th>SN</th>
                        <th>Order No.</th>
                        <th>Customer</th>
                        <th>Total</th>
                        <th>Marketplace Fee</th>
                        <th>Status</th>
                        <th>Ordered Date</th>
                    </tr>
                    </thead>
                    <tbody>
                    {(isLoading ? new Array(8).fill(null) : dashboard?.recentOrders ?? []).map((order, idx) => (
                        <tr key={order?.orderNumber ?? `skeleton-${idx}`}>
                            <td>{idx + 1}</td>
                            <td>{order?.orderNumber ?? "..."}</td>
                            <td>{order?.customerName ?? "..."}</td>
                            <td>{order ? formatCurrency(order.total) : "..."}</td>
                            <td>{order ? formatCurrency(order.marketplaceFee) : "..."}</td>
                            <td>
                                {order ? (
                                    <span className={`badge ${statusClassMap[order.status] ?? "gray"}`}>
                                        {order.status}
                                    </span>
                                ) : (
                                    <span className="badge gray">Loading</span>
                                )}
                            </td>
                            <td>
                                {order
                                    ? new Date(order.orderedAt).toLocaleDateString("en-IN", {
                                        year: "numeric",
                                        month: "2-digit",
                                        day: "2-digit",
                                    })
                                    : "..."}
                            </td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            </section>

            <AddProductModal
                isOpen={isModalOpen}
                onClose={() => setIsModalOpen(false)}
                onCreated={loadDashboard}
            />
        </>
    );
}
