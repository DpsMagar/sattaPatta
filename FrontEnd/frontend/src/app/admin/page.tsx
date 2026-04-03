"use client";

import { useCallback, useEffect, useMemo, useState } from "react";
import AddProductModal from "@/src/components/admin/addProductModal";
import { API_BASE, apiFetch, apiJson } from "@/src/lib/api";
import type { AdminOrder, DashboardOverview, OrderAction } from "@/src/lib/types";

const statusClassMap: Record<string, string> = {
    COMPLETED: "success",
    SUCCESS: "success",
    PAID: "success",
    PROCESSING: "warning",
    PENDING: "neutral",
    REQUESTED: "warning",
    CANCELLATION_REQUESTED: "warning",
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
const API_ORIGIN = API_BASE.replace(/\/api\/?$/, "");

type OrderActionDialogState = {
    order: AdminOrder;
    action: OrderAction;
};

const buildImageUrl = (value?: string | null) => {
    if (!value) return null;
    if (value.startsWith("http://") || value.startsWith("https://")) return value;
    if (value.startsWith("/")) return `${API_ORIGIN}${value}`;
    return `${API_ORIGIN}/images/uploads/${value}`;
};

export default function AdminDashboardPage() {
    const [isModalOpen, setIsModalOpen] = useState(false);
    const [isLoading, setIsLoading] = useState(true);
    const [dashboard, setDashboard] = useState<DashboardOverview | null>(null);
    const [orders, setOrders] = useState<AdminOrder[]>([]);
    const [error, setError] = useState<string | null>(null);
    const [actionTarget, setActionTarget] = useState<number | null>(null);
    const [viewTarget, setViewTarget] = useState<AdminOrder | null>(null);
    const [actionDialog, setActionDialog] = useState<OrderActionDialogState | null>(null);
    const [actionNotes, setActionNotes] = useState("");
    const [draftFilters, setDraftFilters] = useState<DashboardFilters>(initialFilters);
    const [appliedFilters, setAppliedFilters] = useState<DashboardFilters>(initialFilters);

    const loadDashboard = useCallback(async () => {
        setIsLoading(true);
        setError(null);
        try {
            const [overviewPayload, orderPayload] = await Promise.all([
                apiJson<DashboardOverview>("/admin/dashboard/overview"),
                apiJson<AdminOrder[]>("/admin/orders"),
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

    const triggerAction = useCallback(async (id: number, action: OrderAction) => {
        const notes = actionNotes.trim();
        if (!notes) {
            setError("Admin notes are required.");
            return;
        }
        setActionTarget(id);
        setError(null);
        try {
            await apiFetch(`/admin/orders/${id}`, {
                method: "PATCH",
                body: JSON.stringify({ action, notes }),
            });
            await loadDashboard();
            setActionDialog(null);
            setActionNotes("");
            setViewTarget((current) => (current?.id === id ? null : current));
        } catch (actionError) {
            console.error("Unable to update order", actionError);
            setError(actionError instanceof Error ? actionError.message : "Unable to update order.");
        } finally {
            setActionTarget(null);
        }
    }, [actionNotes, loadDashboard]);

    const openActionDialog = useCallback((order: AdminOrder, action: OrderAction) => {
        setError(null);
        setActionDialog({ order, action });
        setActionNotes(action === "COMPLETE" ? "Marked as successful by admin." : "Cancelled by admin.");
    }, []);

    const closeActionDialog = useCallback(() => {
        if (actionTarget !== null) return;
        setActionDialog(null);
        setActionNotes("");
    }, [actionTarget]);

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
            {viewTarget && (
                <div className="minimal-order-modal">
                    <div className="minimal-order-modal__backdrop" onClick={() => setViewTarget(null)} />
                    <div className="minimal-order-modal__card">
                        <div className="minimal-order-modal__head">
                            <div>
                                <p className="panel-sub">Order details</p>
                                <h2>{`ORD-${viewTarget.id}`}</h2>
                            </div>
                            <button
                                type="button"
                                className="minimal-order-modal__close"
                                onClick={() => setViewTarget(null)}
                                aria-label="Close order details"
                            >
                                ×
                            </button>
                        </div>
                        <div className="minimal-order-modal__media">
                            {buildImageUrl(viewTarget.primaryImage) ? (
                                <img
                                    src={buildImageUrl(viewTarget.primaryImage) ?? ""}
                                    alt={viewTarget.itemTitle ?? `Order ${viewTarget.id} item`}
                                    className="minimal-order-modal__image"
                                />
                            ) : (
                                <div className="minimal-order-modal__image minimal-order-modal__image--placeholder">
                                    No image
                                </div>
                            )}
                            {buildImageUrl(viewTarget.secondaryImage) ? (
                                <img
                                    src={buildImageUrl(viewTarget.secondaryImage) ?? ""}
                                    alt={`${viewTarget.itemTitle ?? `Order ${viewTarget.id} item`} alternate`}
                                    className="minimal-order-modal__image"
                                />
                            ) : null}
                        </div>
                        <div className="minimal-order-modal__grid">
                            <div style={{ gridColumn: "1 / -1" }}>
                                <label>Item</label>
                                <p>{viewTarget.itemTitle?.trim() ? viewTarget.itemTitle : "-"}</p>
                            </div>
                            <div>
                                <label>Customer</label>
                                <p>{viewTarget.buyer}</p>
                            </div>
                            <div>
                                <label>Seller</label>
                                <p>{viewTarget.seller}</p>
                            </div>
                            <div>
                                <label>Listing Type</label>
                                <p>{viewTarget.listingType}</p>
                            </div>
                            <div>
                                <label>Total</label>
                                <p>{formatCurrency(viewTarget.totalAmount)}</p>
                            </div>
                            <div>
                                <label>Payment Method</label>
                                <p>{viewTarget.paymentMethod}</p>
                            </div>
                            <div>
                                <label>Payment Status</label>
                                <p>{viewTarget.paymentStatus}</p>
                            </div>
                            <div>
                                <label>Order Status</label>
                                <p>{viewTarget.orderStatus}</p>
                            </div>
                            <div style={{ gridColumn: "1 / -1" }}>
                                <label>Admin Notes</label>
                                <p>{viewTarget.adminNotes?.trim() ? viewTarget.adminNotes : "-"}</p>
                            </div>
                            <div>
                                <label>Ordered Date</label>
                                <p>
                                    {new Date(viewTarget.orderedAt).toLocaleString("en-IN", {
                                        year: "numeric",
                                        month: "2-digit",
                                        day: "2-digit",
                                        hour: "2-digit",
                                        minute: "2-digit",
                                    })}
                                </p>
                            </div>
                        </div>
                    </div>
                </div>
            )}

            {actionDialog && (
                <div className="minimal-order-modal">
                    <div className="minimal-order-modal__backdrop" onClick={closeActionDialog} />
                    <div className="minimal-order-modal__card minimal-order-modal__card--compact">
                        <div className="minimal-order-modal__head">
                            <div>
                                <p className="panel-sub">Confirmation</p>
                                <h2>{actionDialog.action === "COMPLETE" ? "Mark as success" : "Cancel order"}</h2>
                            </div>
                            <button
                                type="button"
                                className="minimal-order-modal__close"
                                onClick={closeActionDialog}
                                aria-label="Close confirmation dialog"
                                disabled={actionTarget === actionDialog.order.id}
                            >
                                ×
                            </button>
                        </div>
                        <div className="minimal-order-modal__body">
                            <p className="minimal-order-modal__copy">
                                {actionDialog.action === "COMPLETE"
                                    ? `Add admin notes before marking ORD-${actionDialog.order.id} as successful.`
                                    : `Add admin notes before cancelling ORD-${actionDialog.order.id}.`}
                            </p>
                            <label className="minimal-order-modal__field">
                                <span>Admin Notes</span>
                                <textarea
                                    value={actionNotes}
                                    onChange={(e) => setActionNotes(e.target.value)}
                                    rows={4}
                                    placeholder={actionDialog.action === "COMPLETE" ? "Explain why this payment is being confirmed." : "Explain why this order is being cancelled."}
                                />
                            </label>
                        </div>
                        <div className="minimal-order-modal__actions">
                            <button
                                type="button"
                                className="admin-order-actions__btn"
                                onClick={closeActionDialog}
                                disabled={actionTarget === actionDialog.order.id}
                            >
                                Back
                            </button>
                            <button
                                type="button"
                                className={`admin-order-actions__btn ${actionDialog.action === "COMPLETE"
                                    ? "admin-order-actions__btn--success"
                                    : "admin-order-actions__btn--danger"}`}
                                disabled={actionTarget === actionDialog.order.id}
                                onClick={() => void triggerAction(actionDialog.order.id, actionDialog.action)}
                            >
                                {actionTarget === actionDialog.order.id ? "Working..." : actionDialog.action === "COMPLETE" ? "Confirm Success" : "Confirm Cancel"}
                            </button>
                        </div>
                    </div>
                </div>
            )}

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
                        <th>Status</th>
                        <th>Ordered Date</th>
                        <th>Action</th>
                    </tr>
                    </thead>
                    <tbody>
                    {(isLoading ? new Array(8).fill(null) : filteredOrders).map((order, idx) => {
                        const canMarkSuccess = order ? !["SUCCESS", "PAID"].includes(order.paymentStatus) : false;
                        const canCancel = order ? ["SUCCESS", "PAID"].includes(order.paymentStatus) : false;

                        return (
                            <tr key={order?.id ?? `skeleton-${idx}`}>
                                <td>{idx + 1}</td>
                                <td>{order ? `ORD-${order.id}` : "..."}</td>
                                <td>{order?.buyer ?? "..."}</td>
                                <td>{order ? formatCurrency(order.totalAmount) : "..."}</td>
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
                                <td>
                                    {order ? (
                                        <div className="admin-order-actions">
                                            <button
                                                type="button"
                                                className="admin-order-actions__btn"
                                                onClick={() => setViewTarget(order)}
                                                aria-label={`View details for order ${order.id}`}
                                                title="View details"
                                            >
                                                <span aria-hidden="true" className="admin-order-actions__icon">
                                                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
                                                        <path d="M2 12s3.6-6 10-6 10 6 10 6-3.6 6-10 6-10-6-10-6Z" />
                                                        <circle cx="12" cy="12" r="3" />
                                                    </svg>
                                                </span>
                                            </button>
                                            {canMarkSuccess && (
                                                <button
                                                    type="button"
                                                    className="admin-order-actions__btn admin-order-actions__btn--success"
                                                    disabled={actionTarget === order.id}
                                                    onClick={() => openActionDialog(order, "COMPLETE")}
                                                >
                                                    {actionTarget === order.id ? "Working..." : "Success"}
                                                </button>
                                            )}
                                            {canCancel && (
                                                <button
                                                    type="button"
                                                    className="admin-order-actions__btn admin-order-actions__btn--danger"
                                                    disabled={actionTarget === order.id}
                                                    onClick={() => openActionDialog(order, "REFUND")}
                                                >
                                                    {actionTarget === order.id ? "Working..." : "Cancel"}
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

            <AddProductModal
                isOpen={isModalOpen}
                onClose={() => setIsModalOpen(false)}
                onCreated={loadDashboard}
            />

            <style jsx>{`
                .admin-order-actions {
                    display: flex;
                    align-items: center;
                    gap: 8px;
                    flex-wrap: wrap;
                }

                .admin-order-actions__btn {
                    border: 1px solid #d6dae1;
                    background: #ffffff;
                    color: #1f2937;
                    border-radius: 999px;
                    padding: 6px 12px;
                    font-size: 12px;
                    line-height: 1;
                    cursor: pointer;
                    transition: background 0.18s ease, border-color 0.18s ease, color 0.18s ease;
                }

                .admin-order-actions__icon {
                    display: inline-flex;
                    align-items: center;
                    justify-content: center;
                    width: 14px;
                    height: 14px;
                }

                .admin-order-actions__icon svg {
                    width: 14px;
                    height: 14px;
                    display: block;
                }

                .admin-order-actions__btn:hover:not(:disabled) {
                    background: #f7f8fa;
                }

                .admin-order-actions__btn:disabled {
                    opacity: 0.55;
                    cursor: not-allowed;
                }

                .admin-order-actions__btn--success {
                    border-color: #cfe3d7;
                    color: #1d5f3a;
                    background: #f5fbf7;
                }

                .admin-order-actions__btn--success:hover:not(:disabled) {
                    background: #edf7f1;
                }

                .admin-order-actions__btn--danger {
                    border-color: #ecd0d0;
                    color: #a13c3c;
                    background: #fdf6f6;
                }

                .admin-order-actions__btn--danger:hover:not(:disabled) {
                    background: #faeeee;
                }

                .minimal-order-modal {
                    position: fixed;
                    inset: 0;
                    z-index: 1100;
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    padding: 24px;
                }

                .minimal-order-modal__backdrop {
                    position: absolute;
                    inset: 0;
                    background: rgba(15, 23, 42, 0.38);
                    backdrop-filter: blur(4px);
                }

                .minimal-order-modal__card {
                    position: relative;
                    width: min(560px, 100%);
                    border-radius: 18px;
                    border: 1px solid #e7eaf0;
                    background: #ffffff;
                    box-shadow: 0 30px 80px rgba(15, 23, 42, 0.12);
                    padding: 22px;
                }

                .minimal-order-modal__card--compact {
                    width: min(520px, 100%);
                }

                .minimal-order-modal__head {
                    display: flex;
                    align-items: flex-start;
                    justify-content: space-between;
                    gap: 16px;
                    margin-bottom: 16px;
                }

                .minimal-order-modal__head h2 {
                    margin: 4px 0 0;
                    font-size: 22px;
                    line-height: 1.2;
                    color: #111827;
                }

                .minimal-order-modal__close {
                    border: 0;
                    background: transparent;
                    color: #6b7280;
                    font-size: 28px;
                    line-height: 1;
                    cursor: pointer;
                    padding: 0;
                }

                .minimal-order-modal__grid {
                    display: grid;
                    grid-template-columns: repeat(2, minmax(0, 1fr));
                    gap: 14px 18px;
                }

                .minimal-order-modal__media {
                    display: grid;
                    grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
                    gap: 12px;
                    margin-bottom: 18px;
                }

                .minimal-order-modal__image {
                    width: 100%;
                    height: 156px;
                    object-fit: cover;
                    border-radius: 14px;
                    border: 1px solid #e7eaf0;
                    background: #f8fafc;
                }

                .minimal-order-modal__image--placeholder {
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    color: #7b8794;
                    font-size: 13px;
                }

                .minimal-order-modal__grid label {
                    display: block;
                    margin-bottom: 4px;
                    font-size: 11px;
                    letter-spacing: 0.08em;
                    text-transform: uppercase;
                    color: #7b8794;
                }

                .minimal-order-modal__grid p {
                    margin: 0;
                    font-size: 14px;
                    line-height: 1.5;
                    color: #111827;
                }

                .minimal-order-modal__body {
                    display: grid;
                    gap: 14px;
                }

                .minimal-order-modal__copy {
                    margin: 0;
                    font-size: 14px;
                    line-height: 1.6;
                    color: #4b5563;
                }

                .minimal-order-modal__field {
                    display: grid;
                    gap: 8px;
                }

                .minimal-order-modal__field span {
                    font-size: 11px;
                    letter-spacing: 0.08em;
                    text-transform: uppercase;
                    color: #7b8794;
                }

                .minimal-order-modal__field textarea {
                    width: 100%;
                    min-height: 110px;
                    resize: vertical;
                    border: 1px solid #d6dae1;
                    border-radius: 14px;
                    padding: 12px 14px;
                    font-size: 14px;
                    line-height: 1.5;
                    color: #111827;
                    background: #fff;
                    outline: none;
                }

                .minimal-order-modal__field textarea:focus {
                    border-color: #aeb7c2;
                    box-shadow: 0 0 0 3px rgba(174, 183, 194, 0.18);
                }

                .minimal-order-modal__actions {
                    display: flex;
                    justify-content: flex-end;
                    gap: 8px;
                    margin-top: 18px;
                }

                @media (max-width: 720px) {
                    .minimal-order-modal__card {
                        padding: 18px;
                    }

                    .minimal-order-modal__grid {
                        grid-template-columns: 1fr;
                    }
                }
            `}</style>
        </>
    );
}
