"use client";

import { useCallback, useEffect, useMemo, useState } from "react";
import { API_BASE, apiFetch, apiJson } from "@/src/lib/api";
import type { AdminOrder } from "@/src/lib/types";

const API_ORIGIN = API_BASE.replace(/\/api\/?$/, "");

const formatMoney = (value?: number) =>
    value === null || value === undefined ? "-" : `Rs. ${value.toLocaleString("en-IN")}`;

const buildImageUrl = (value?: string | null) => {
    if (!value) return "/images/product-01.jpg";
    if (value.startsWith("http://") || value.startsWith("https://")) return value;
    if (value.startsWith("/")) return `${API_ORIGIN}${value}`;
    return `${API_ORIGIN}/images/uploads/${value}`;
};

export default function RefundProcessingPage() {
    const [rows, setRows] = useState<AdminOrder[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [actionTarget, setActionTarget] = useState<number | null>(null);

    const loadRefunds = useCallback(async () => {
        setLoading(true);
        setError(null);
        try {
            const payload = await apiJson<AdminOrder[]>("/admin/orders/refund-processing");
            setRows(payload);
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to load refund processing queue");
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => {
        void loadRefunds();
    }, [loadRefunds]);

    const handleRefund = useCallback(async (id: number) => {
        setActionTarget(id);
        setError(null);
        try {
            await apiFetch(`/admin/orders/${id}`, {
                method: "PATCH",
                body: JSON.stringify({
                    action: "PROCESS_REFUND",
                    notes: "Refund processed by admin.",
                }),
            });
            await loadRefunds();
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to process refund");
        } finally {
            setActionTarget(null);
        }
    }, [loadRefunds]);

    const orderedRows = useMemo(() => rows, [rows]);

    return (
        <>
            <div className="panel-head">
                <div>
                    <h1>Refund Processing</h1>
                    <p className="panel-sub">Approved cancellation refunds waiting for payout handling.</p>
                </div>
                <div className="panel-tools">
                    <button className="ops-btn-line" onClick={() => void loadRefunds()}>Refresh</button>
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
                        <th>Paid</th>
                        <th>Refundable</th>
                        <th>Action</th>
                    </tr>
                    </thead>
                    <tbody>
                    {(loading ? new Array(6).fill(null) : orderedRows).map((row, idx) => (
                        <tr key={row?.id ?? `refund-${idx}`}>
                            <td>{row ? `ORD-${row.id}` : "..."}</td>
                            <td>
                                {row ? (
                                    <div className="refund-item-cell">
                                        <img
                                            src={buildImageUrl(row.primaryImage)}
                                            alt={row.itemTitle ?? "Refund item"}
                                            className="refund-item-cell__image"
                                        />
                                        <div className="refund-item-cell__copy">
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
                            <td>{row ? formatMoney(row.refundAmount) : "..."}</td>
                            <td>
                                {row ? (
                                    <button
                                        type="button"
                                        className="refund-actions__btn"
                                        disabled={actionTarget === row.id}
                                        onClick={() => void handleRefund(row.id)}
                                    >
                                        {actionTarget === row.id ? "Processing..." : "Mark Refunded"}
                                    </button>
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
                .refund-item-cell {
                    display: grid;
                    grid-template-columns: 56px minmax(0, 1fr);
                    gap: 12px;
                    align-items: center;
                    min-width: 220px;
                }

                .refund-item-cell__image {
                    width: 56px;
                    height: 56px;
                    object-fit: cover;
                    border-radius: 12px;
                    background: #f3f4f6;
                    border: 1px solid #e5e7eb;
                }

                .refund-item-cell__copy {
                    display: grid;
                    gap: 3px;
                    min-width: 0;
                }

                .refund-item-cell__copy strong {
                    font-size: 13px;
                    line-height: 1.4;
                    color: #111827;
                }

                .refund-item-cell__copy span {
                    font-size: 12px;
                    color: #6b7280;
                }

                .refund-actions__btn {
                    border-radius: 999px;
                    border: 1px solid #cfe3d7;
                    background: #f5fbf7;
                    color: #1d5f3a;
                    padding: 7px 12px;
                    font-size: 12px;
                    cursor: pointer;
                }

                .refund-actions__btn:disabled {
                    opacity: 0.55;
                    cursor: not-allowed;
                }
            `}</style>
        </>
    );
}
