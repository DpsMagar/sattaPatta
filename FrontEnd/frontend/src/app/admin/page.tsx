"use client";

import { useCallback, useEffect, useMemo, useState } from "react";
import AddProductModal from "@/src/components/admin/addProductModal";
import { apiFetch } from "@/src/lib/api";
import type { AdminOrder, DashboardOverview } from "@/src/lib/types";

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

const toLocalDate = (value: string) => {
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) return "";
    const month = String(date.getMonth() + 1).padStart(2, "0");
    const day = String(date.getDate()).padStart(2, "0");
    return `${date.getFullYear()}-${month}-${day}`;
};

const includesIgnoreCase = (value: string, query: string) =>
    value.toLowerCase().includes(query.trim().toLowerCase());

type DashboardFilters = {
    startDate: string;
    endDate: string;
    paymentGateway: string;
    orderNo: string;
    status: string;
};

const initialFilters: DashboardFilters = {
    startDate: "",
    endDate: "",
    paymentGateway: "",
    orderNo: "",
    status: "",
};

const FILTER_DEBOUNCE_MS = 300;

export default function AdminDashboardPage() {
    const [isModalOpen, setIsModalOpen] = useState(false);
    const [isLoading, setIsLoading] = useState(true);
    const [dashboard, setDashboard] = useState<DashboardOverview | null>(null);
    const [orders, setOrders] = useState<AdminOrder[]>([]);
    const [error, setError] = useState<string | null>(null);
    const [draftFilters, setDraftFilters] = useState<DashboardFilters>(initialFilters);
    const [appliedFilters, setAppliedFilters] = useState<DashboardFilters>(initialFilters);

    const loadDashboard = useCallback(async () => {
        setIsLoading(true);
        setError(null);
        try {
            const [overviewRes, ordersRes] = await Promise.all([
                apiFetch("/admin/dashboard/overview"),
                apiFetch("/admin/orders"),
            ]);
            const [overviewPayload, orderPayload] = await Promise.all([
                overviewRes.json() as Promise<DashboardOverview>,
                ordersRes.json() as Promise<AdminOrder[]>,
            ]);
            setDashboard(overviewPayload);
            setOrders(orderPayload);
        } catch (loadError) {
            console.error("Unable to load dashboard", loadError);
            setError("Unable to load latest metrics right now.");
        } finally {
            setIsLoading(false);
        }
    }, []);

    useEffect(() => {
        void loadDashboard();
    }, [loadDashboard]);

    useEffect(() => {
        const timeout = setTimeout(() => {
            setAppliedFilters(draftFilters);
        }, FILTER_DEBOUNCE_MS);
        return () => clearTimeout(timeout);
    }, [draftFilters]);

    const summaryCards = useMemo(() => ([
        { label: "Total Products", value: dashboard?.summary?.totalProducts?.toLocaleString() ?? "--" },
        { label: "Live Listings", value: dashboard?.summary?.liveListings?.toLocaleString() ?? "--" },
        { label: "Pending Orders", value: dashboard?.summary?.pendingOrders?.toLocaleString() ?? "--" },
        { label: "Weekly Revenue", value: formatCurrency(dashboard?.summary?.weeklyRevenue) },
    ]), [dashboard]);

    const filteredOrders = useMemo(() => {
        return orders.filter((order) => {
            const orderDate = toLocalDate(order.orderedAt);
            if (appliedFilters.startDate && orderDate < appliedFilters.startDate) return false;
            if (appliedFilters.endDate && orderDate > appliedFilters.endDate) return false;
            if (appliedFilters.paymentGateway && order.paymentMethod !== appliedFilters.paymentGateway) return false;
            if (appliedFilters.orderNo && !includesIgnoreCase(`ORD-${order.id}`, appliedFilters.orderNo)) return false;
            return !appliedFilters.status || order.paymentStatus === appliedFilters.status;
        });
    }, [orders, appliedFilters]);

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
                        <input
                            type="date"
                            value={draftFilters.startDate}
                            onChange={(e) => setDraftFilters((prev) => ({ ...prev, startDate: e.target.value }))}
                        />
                    </div>
                    <div className="filter-cell">
                        <label>End Date</label>
                        <input
                            type="date"
                            value={draftFilters.endDate}
                            onChange={(e) => setDraftFilters((prev) => ({ ...prev, endDate: e.target.value }))}
                        />
                    </div>
                    <div className="filter-cell">
                        <label>Payment Gateway</label>
                        <select
                            value={draftFilters.paymentGateway}
                            onChange={(e) => setDraftFilters((prev) => ({ ...prev, paymentGateway: e.target.value }))}
                        >
                            <option value="">All gateways</option>
                            <option value="ESEWA">ESEWA</option>
                            <option value="KHALTI">KHALTI</option>
                            <option value="BANK">BANK</option>
                        </select>
                    </div>
                    <div className="filter-cell">
                        <label>Ticket / Order No.</label>
                        <input
                            type="text"
                            placeholder="Search"
                            value={draftFilters.orderNo}
                            onChange={(e) => setDraftFilters((prev) => ({ ...prev, orderNo: e.target.value }))}
                        />
                    </div>
                    <div className="filter-cell">
                        <label>Status</label>
                        <select
                            value={draftFilters.status}
                            onChange={(e) => setDraftFilters((prev) => ({ ...prev, status: e.target.value }))}
                        >
                            <option value="">Any status</option>
                            <option value="PENDING">Pending</option>
                            <option value="PAID">Paid</option>
                            <option value="FAILED">Failed</option>
                        </select>
                    </div>
                    <div className="filter-cell">
                        <label>Clear</label>
                        <button
                            type="button"
                            onClick={() => {
                                setDraftFilters(initialFilters);
                                setAppliedFilters(initialFilters);
                            }}
                        >
                            Clear
                        </button>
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
                    {(isLoading ? new Array(8).fill(null) : filteredOrders).map((order, idx) => (
                        <tr key={order?.id ?? `skeleton-${idx}`}>
                            <td>{idx + 1}</td>
                            <td>{order ? `ORD-${order.id}` : "..."}</td>
                            <td>{order?.buyer ?? "..."}</td>
                            <td>{order ? formatCurrency(order.totalAmount) : "..."}</td>
                            <td>{order ? formatCurrency(Math.round(order.totalAmount * 0.08)) : "..."}</td>
                            <td>
                                {order ? (
                                    <span className={`badge ${statusClassMap[order.paymentStatus] ?? "gray"}`}>
                                        {order.paymentStatus}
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
