"use client";

import { useCallback, useEffect, useMemo, useState } from "react";
import { API_BASE, apiFetch, apiJson } from "@/src/lib/api";
import type { AdminOrder, OrderAction } from "@/src/lib/types";

const API_ORIGIN = API_BASE.replace(/\/api\/?$/, "");

const formatMoney = (value?: number) =>
    value === null || value === undefined ? "-" : `Rs. ${value.toLocaleString("en-IN")}`;

const buildImageUrl = (value?: string | null) => {
    if (!value) return "/images/product-01.jpg";
    if (value.startsWith("http://") || value.startsWith("https://")) return value;
    if (value.startsWith("/")) return `${API_ORIGIN}${value}`;
    return `${API_ORIGIN}/images/uploads/${value}`;
};

export default function CancellationRequestsPage() {
    const [rows, setRows] = useState<AdminOrder[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [actionTarget, setActionTarget] = useState<number | null>(null);
    const [isSuperAdmin, setIsSuperAdmin] = useState(false);

    useEffect(() => {
        if (typeof window === "undefined") return;
        setIsSuperAdmin(localStorage.getItem("sp_admin_role") === "SUPER_ADMIN");
    }, []);

    const loadRequests = useCallback(async () => {
        setLoading(true);
        setError(null);
        try {
            const payload = await apiJson<AdminOrder[]>("/admin/orders/cancellation-requests");
            setRows(payload);
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to load cancellation requests");
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => {
        if (!isSuperAdmin) return;
        void loadRequests();
    }, [isSuperAdmin, loadRequests]);

    const handleAction = useCallback(async (id: number, action: OrderAction) => {
        setActionTarget(id);
        setError(null);
        try {
            await apiFetch(`/admin/orders/${id}`, {
                method: "PATCH",
                body: JSON.stringify({
                    action,
                    notes: action === "APPROVE_CANCELLATION"
                        ? "Cancellation request approved by super admin."
                        : "Cancellation request rejected by super admin.",
                }),
            });
            await loadRequests();
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to update cancellation request");
        } finally {
            setActionTarget(null);
        }
    }, [loadRequests]);

    const orderedRows = useMemo(() => rows, [rows]);

    if (!isSuperAdmin) {
        return (
            <div className="notice-error">
                This section is available only to super admins.
            </div>
        );
    }

    return (
        <>
            <div className="panel-head">
                <div>
                    <h1>Cancellation Processing</h1>
                    <p className="panel-sub">Review customer cancellation requests for completed item orders.</p>
                </div>
                <div className="panel-tools">
                    <button className="ops-btn-line" onClick={() => void loadRequests()}>Refresh</button>
                </div>
            </div>

            {error && <div className="notice-error">{error}</div>}

            <section className="ops-table-wrap">
                <table className="ops-table">
                    <thead>
                    <tr>
                        <th>Order</th>
                        <th>Item</th>
                        <th>Buyer</th>
                        <th>Reason</th>
                        <th>Amount</th>
                        <th>Requested</th>
                        <th>Action</th>
                    </tr>
                    </thead>
                    <tbody>
                    {(loading ? new Array(6).fill(null) : orderedRows).map((row, idx) => (
                        <tr key={row?.id ?? `request-${idx}`}>
                            <td>{row ? `ORD-${row.id}` : "..."}</td>
                            <td>
                                {row ? (
                                    <div className="cancel-item-cell">
                                        <img
                                            src={buildImageUrl(row.primaryImage)}
                                            alt={row.itemTitle ?? "Requested item"}
                                            className="cancel-item-cell__image"
                                        />
                                        <div className="cancel-item-cell__copy">
                                            <strong>{row.itemTitle ?? "Purchased item"}</strong>
                                            <span>{row.seller}</span>
                                        </div>
                                    </div>
                                ) : (
                                    "..."
                                )}
                            </td>
                            <td>{row?.buyer ?? "..."}</td>
                            <td>{row?.customerCancellationReason ?? "..."}</td>
                            <td>{row ? formatMoney(row.totalAmount) : "..."}</td>
                            <td>
                                {row
                                    ? new Date(row.orderedAt).toLocaleDateString("en-IN", {
                                        year: "numeric",
                                        month: "2-digit",
                                        day: "2-digit",
                                    })
                                    : "..."}
                            </td>
                            <td>
                                {row ? (
                                    <div className="cancel-actions">
                                        <button
                                            type="button"
                                            className="cancel-actions__btn cancel-actions__btn--approve"
                                            disabled={actionTarget === row.id}
                                            onClick={() => void handleAction(row.id, "APPROVE_CANCELLATION")}
                                        >
                                            {actionTarget === row.id ? "Working..." : "Approve"}
                                        </button>
                                        <button
                                            type="button"
                                            className="cancel-actions__btn cancel-actions__btn--reject"
                                            disabled={actionTarget === row.id}
                                            onClick={() => void handleAction(row.id, "REJECT_CANCELLATION")}
                                        >
                                            {actionTarget === row.id ? "Working..." : "Reject"}
                                        </button>
                                    </div>
                                ) : (
                                    "..."
                                )}
                            </td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            </section>

            <style jsx>{`
                .cancel-item-cell {
                    display: grid;
                    grid-template-columns: 56px minmax(0, 1fr);
                    gap: 12px;
                    align-items: center;
                    min-width: 220px;
                }

                .cancel-item-cell__image {
                    width: 56px;
                    height: 56px;
                    object-fit: cover;
                    border-radius: 12px;
                    background: #f3f4f6;
                    border: 1px solid #e5e7eb;
                }

                .cancel-item-cell__copy {
                    display: grid;
                    gap: 3px;
                    min-width: 0;
                }

                .cancel-item-cell__copy strong {
                    font-size: 13px;
                    line-height: 1.4;
                    color: #111827;
                }

                .cancel-item-cell__copy span {
                    font-size: 12px;
                    color: #6b7280;
                }

                .cancel-actions {
                    display: flex;
                    gap: 8px;
                    flex-wrap: wrap;
                }

                .cancel-actions__btn {
                    border-radius: 999px;
                    border: 1px solid #d6dae1;
                    background: #fff;
                    padding: 7px 12px;
                    font-size: 12px;
                    cursor: pointer;
                }

                .cancel-actions__btn:disabled {
                    opacity: 0.55;
                    cursor: not-allowed;
                }

                .cancel-actions__btn--approve {
                    color: #1d5f3a;
                    background: #f5fbf7;
                    border-color: #cfe3d7;
                }

                .cancel-actions__btn--reject {
                    color: #8b3a3a;
                    background: #fdf6f6;
                    border-color: #ecd0d0;
                }
            `}</style>
        </>
    );
}
