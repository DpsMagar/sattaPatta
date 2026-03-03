"use client";

import { useCallback, useEffect, useState } from "react";
import { apiFetch } from "@/src/lib/api";
import type { AdminOrder, OrderAction } from "@/src/lib/types";

const formatMoney = (value?: number) =>
    value === null || value === undefined ? "-" : `Rs. ${value.toLocaleString("en-IN")}`;

const paymentBadgeClass = (status: string) => {
    if (status === "SUCCESS" || status === "PAID") return "success";
    if (status === "PENDING" || status === "REQUESTED") return "warning";
    if (status === "FAILED") return "danger";
    return "gray";
};

const orderBadgeClass = (status: string) => {
    if (status === "SOLD") return "success";
    if (status === "VERIFIED" || status === "PENDING_VERIFICATION") return "warning";
    if (status === "REMOVED") return "danger";
    return "gray";
};

export default function OrdersPage() {
    const [rows, setRows] = useState<AdminOrder[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [actionTarget, setActionTarget] = useState<number | null>(null);

    const loadOrders = useCallback(async () => {
        setLoading(true);
        setError(null);
        try {
            const res = await apiFetch("/admin/orders");
            const payload: AdminOrder[] = await res.json();
            setRows(payload);
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to load orders");
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => {
        void loadOrders();
    }, [loadOrders]);

    const triggerAction = useCallback(async (id: number, action: OrderAction) => {
        setActionTarget(id);
        setError(null);
        try {
            await apiFetch(`/admin/orders/${id}`, {
                method: "PATCH",
                body: JSON.stringify({ action }),
            });
            await loadOrders();
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to update order");
        } finally {
            setActionTarget(null);
        }
    }, [loadOrders]);

    return (
        <>
            <div className="panel-head">
                <div>
                    <h1>Orders</h1>
                    <p className="panel-sub">Payment and fulfillment tracking for all marketplace orders.</p>
                </div>
                <div className="panel-tools">
                    <button className="ops-btn-line" onClick={() => void loadOrders()}>Refresh</button>
                </div>
            </div>

            {error && <div className="notice-error">{error}</div>}

            <section className="filter-strip">
                <div className="filter-grid">
                    <div className="filter-cell">
                        <label>Payment Status</label>
                        <select defaultValue="">
                            <option value="">All payments</option>
                            <option value="PAID">Paid</option>
                            <option value="PENDING">Pending</option>
                            <option value="FAILED">Failed</option>
                        </select>
                    </div>
                    <div className="filter-cell">
                        <label>Order Status</label>
                        <select defaultValue="">
                            <option value="">All orders</option>
                            <option value="SOLD">Sold</option>
                            <option value="VERIFIED">Verified</option>
                            <option value="PENDING_VERIFICATION">Pending</option>
                        </select>
                    </div>
                    <div className="filter-cell">
                        <label>Payment Method</label>
                        <input type="text" placeholder="ESEWA, KHALTI" />
                    </div>
                    <div className="filter-cell">
                        <label>Buyer</label>
                        <input type="text" placeholder="Buyer name" />
                    </div>
                    <div className="filter-cell">
                        <label>Order Date</label>
                        <input type="date" />
                    </div>
                    <div className="filter-cell">
                        <label>Run</label>
                        <button type="button">Search</button>
                    </div>
                </div>
            </section>

            <section className="ops-table-wrap">
                <table className="ops-table">
                    <thead>
                    <tr>
                        <th>ID</th>
                        <th>Buyer</th>
                        <th>Seller</th>
                        <th>Type</th>
                        <th>Amount</th>
                        <th>Payment Method</th>
                        <th>Payment Status</th>
                        <th>Order Status</th>
                        <th>Ordered At</th>
                        <th>Action</th>
                    </tr>
                    </thead>
                    <tbody>
                    {(loading ? new Array(10).fill(null) : rows).map((row, idx) => {
                        const canComplete = row ? row.orderStatus !== "SOLD" : false;
                        const canRefund = row ? ["SUCCESS", "PAID"].includes(row.paymentStatus) : false;
                        return (
                            <tr key={row?.id ?? `loading-${idx}`}>
                                <td>{row?.id ?? "..."}</td>
                                <td>{row?.buyer ?? "..."}</td>
                                <td>{row?.seller ?? "..."}</td>
                                <td>{row?.listingType ?? "..."}</td>
                                <td>{row ? formatMoney(row.totalAmount) : "..."}</td>
                                <td>{row?.paymentMethod ?? "..."}</td>
                                <td>
                                    {row ? (
                                        <span className={`badge ${paymentBadgeClass(row.paymentStatus)}`}>
                                            {row.paymentStatus}
                                        </span>
                                    ) : (
                                        <span className="badge gray">Loading</span>
                                    )}
                                </td>
                                <td>
                                    {row ? (
                                        <span className={`badge ${orderBadgeClass(row.orderStatus)}`}>
                                            {row.orderStatus}
                                        </span>
                                    ) : (
                                        <span className="badge gray">Loading</span>
                                    )}
                                </td>
                                <td>
                                    {row
                                        ? new Date(row.orderedAt).toLocaleString("en-IN", {
                                            year: "numeric",
                                            month: "2-digit",
                                            day: "2-digit",
                                            hour: "2-digit",
                                            minute: "2-digit",
                                        })
                                        : "..."}
                                </td>
                                <td>
                                    {row ? (
                                        <div className="table-actions">
                                            <button className="link-action" type="button" onClick={() => alert(`Viewing order ${row.id}`)}>
                                                View
                                            </button>
                                            {canComplete && (
                                                <button
                                                    className="link-action"
                                                    type="button"
                                                    disabled={row.id === actionTarget}
                                                    onClick={() => void triggerAction(row.id, "COMPLETE")}
                                                >
                                                    Complete
                                                </button>
                                            )}
                                            {canRefund && (
                                                <button
                                                    className="link-action danger"
                                                    type="button"
                                                    disabled={row.id === actionTarget}
                                                    onClick={() => void triggerAction(row.id, "REFUND")}
                                                >
                                                    Refund
                                                </button>
                                            )}
                                        </div>
                                    ) : (
                                        "..."
                                    )}
                                </td>
                            </tr>
                        );
                    })}
                    </tbody>
                </table>
            </section>
        </>
    );
}
