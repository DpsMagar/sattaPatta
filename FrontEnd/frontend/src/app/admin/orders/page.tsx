"use client";

import { useCallback, useEffect, useMemo, useState } from "react";
import { apiFetch, apiJson } from "@/src/lib/api";
import type { AdminOrder, OrderAction } from "@/src/lib/types";

const formatMoney = (value?: number) =>
    value === null || value === undefined ? "-" : `Rs. ${value.toLocaleString("en-IN")}`;

const paymentBadgeClass = (status: string) => {
    if (status === "SUCCESS" || status === "PAID") return "success";
    if (status === "PENDING" || status === "REQUESTED" || status === "CANCELLATION_REQUESTED") return "warning";
    if (status === "FAILED") return "danger";
    return "gray";
};

const orderBadgeClass = (status: string) => {
    if (status === "SOLD") return "success";
    if (status === "VERIFIED" || status === "PENDING_VERIFICATION") return "warning";
    if (status === "REMOVED") return "danger";
    return "gray";
};

const toLocalDate = (value: string) => {
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) return "";
    const month = String(date.getMonth() + 1).padStart(2, "0");
    const day = String(date.getDate()).padStart(2, "0");
    return `${date.getFullYear()}-${month}-${day}`;
};

const includesIgnoreCase = (value: string, query: string) =>
    value.toLowerCase().includes(query.trim().toLowerCase());

type OrderFilters = {
    paymentStatus: string;
    orderStatus: string;
    paymentMethod: string;
    buyer: string;
    orderDate: string;
};

const initialFilters: OrderFilters = {
    paymentStatus: "",
    orderStatus: "",
    paymentMethod: "",
    buyer: "",
    orderDate: "",
};

const FILTER_DEBOUNCE_MS = 300;

type OrderActionDialogState = {
    row: AdminOrder;
    action: OrderAction;
};

export default function OrdersPage() {
    const [rows, setRows] = useState<AdminOrder[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [actionTarget, setActionTarget] = useState<number | null>(null);
    const [viewTarget, setViewTarget] = useState<AdminOrder | null>(null);
    const [actionDialog, setActionDialog] = useState<OrderActionDialogState | null>(null);
    const [actionNotes, setActionNotes] = useState("");
    const [draftFilters, setDraftFilters] = useState<OrderFilters>(initialFilters);
    const [appliedFilters, setAppliedFilters] = useState<OrderFilters>(initialFilters);

    const loadOrders = useCallback(async () => {
        setLoading(true);
        setError(null);
        try {
            const payload = await apiJson<AdminOrder[]>("/admin/orders");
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

    useEffect(() => {
        const timeout = setTimeout(() => {
            setAppliedFilters(draftFilters);
        }, FILTER_DEBOUNCE_MS);
        return () => clearTimeout(timeout);
    }, [draftFilters]);

    const openActionDialog = useCallback((row: AdminOrder, action: OrderAction) => {
        setError(null);
        setActionDialog({ row, action });
        setActionNotes(action === "COMPLETE" ? "Marked as successful by admin." : "Refunded by admin.");
    }, []);

    const closeActionDialog = useCallback(() => {
        if (actionTarget != null) {
            return;
        }
        setActionDialog(null);
        setActionNotes("");
    }, [actionTarget]);

    const triggerAction = useCallback(async (id: number, action: OrderAction) => {
        const notes = actionNotes.trim();
        if (!notes) {
            setError("Admin notes are required");
            return;
        }
        setActionTarget(id);
        setError(null);
        try {
            await apiFetch(`/admin/orders/${id}`, {
                method: "PATCH",
                body: JSON.stringify({ action, notes }),
            });
            await loadOrders();
            setActionDialog(null);
            setActionNotes("");
            setViewTarget((current) => (current?.id === id ? null : current));
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to update order");
        } finally {
            setActionTarget(null);
        }
    }, [actionNotes, loadOrders]);

    const filteredRows = useMemo(() => {
        return rows.filter((row) => {
            if (appliedFilters.paymentStatus && row.paymentStatus !== appliedFilters.paymentStatus) return false;
            if (appliedFilters.orderStatus && row.orderStatus !== appliedFilters.orderStatus) return false;
            if (appliedFilters.paymentMethod && !includesIgnoreCase(row.paymentMethod, appliedFilters.paymentMethod)) return false;
            if (appliedFilters.buyer && !includesIgnoreCase(row.buyer, appliedFilters.buyer)) return false;
            return !appliedFilters.orderDate || toLocalDate(row.orderedAt) === appliedFilters.orderDate;
        });
    }, [rows, appliedFilters]);

    return (
        <>
            {viewTarget && (
                <div className="modal-overlay">
                    <div className="modal">
                        <div className="modal-header">
                            <div>
                                <p className="eyebrow">Order details</p>
                                <h2>Order #{viewTarget.id}</h2>
                            </div>
                            <button className="close-btn" onClick={() => setViewTarget(null)}>
                                ×
                            </button>
                        </div>
                        <div className="modal-body">
                            <div className="detail-grid">
                                <div>
                                    <label>Buyer</label>
                                    <p>{viewTarget.buyer}</p>
                                </div>
                                <div>
                                    <label>Seller</label>
                                    <p>{viewTarget.seller}</p>
                                </div>
                                <div>
                                    <label>Type</label>
                                    <p>{viewTarget.listingType}</p>
                                </div>
                                <div>
                                    <label>Amount</label>
                                    <p>{formatMoney(viewTarget.totalAmount)}</p>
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
                                    <label>Ordered At</label>
                                    <p>{new Date(viewTarget.orderedAt).toLocaleString("en-IN")}</p>
                                </div>
                            </div>
                        </div>
                        <div className="modal-footer">
                            {viewTarget.orderStatus !== "SOLD" && (
                                <button
                                    className="btn btn-primary"
                                    type="button"
                                    disabled={actionTarget === viewTarget.id}
                                    onClick={() => openActionDialog(viewTarget, "COMPLETE")}
                                >
                                    {actionTarget === viewTarget.id ? "Completing..." : "Complete"}
                                </button>
                            )}
                            {["SUCCESS", "PAID"].includes(viewTarget.paymentStatus) && (
                                <button
                                    className="btn btn-danger"
                                    type="button"
                                    disabled={actionTarget === viewTarget.id}
                                    onClick={() => openActionDialog(viewTarget, "REFUND")}
                                >
                                    {actionTarget === viewTarget.id ? "Refunding..." : "Refund"}
                                </button>
                            )}
                            <button className="btn btn-cancel" type="button" onClick={() => setViewTarget(null)}>
                                Close
                            </button>
                        </div>
                    </div>
                </div>
            )}

            {actionDialog && (
                <div className="modal-overlay">
                    <div className="modal modal-sm">
                        <div className="modal-header">
                            <div>
                                <p className="eyebrow">Confirmation</p>
                                <h2>{actionDialog.action === "COMPLETE" ? "Complete order" : "Refund order"}</h2>
                            </div>
                            <button
                                className="close-btn"
                                onClick={closeActionDialog}
                                disabled={actionTarget === actionDialog.row.id}
                            >
                                Ã—
                            </button>
                        </div>
                        <div className="modal-body">
                            <p className="modal-copy">
                                {actionDialog.action === "COMPLETE"
                                    ? `Add admin notes before completing order #${actionDialog.row.id}.`
                                    : `Add admin notes before refunding order #${actionDialog.row.id}.`}
                            </p>
                            <div className="form-field">
                                <label>Admin Notes</label>
                                <textarea
                                    value={actionNotes}
                                    onChange={(e) => setActionNotes(e.target.value)}
                                    placeholder={actionDialog.action === "COMPLETE"
                                        ? "Explain why this order is being completed"
                                        : "Explain why this order is being refunded"}
                                    rows={4}
                                />
                            </div>
                        </div>
                        <div className="modal-footer">
                            <button
                                className="btn btn-cancel"
                                type="button"
                                onClick={closeActionDialog}
                                disabled={actionTarget === actionDialog.row.id}
                            >
                                Cancel
                            </button>
                            <button
                                className={`btn ${actionDialog.action === "COMPLETE" ? "btn-primary" : "btn-danger"}`}
                                type="button"
                                disabled={actionTarget === actionDialog.row.id}
                                onClick={() => void triggerAction(actionDialog.row.id, actionDialog.action)}
                            >
                                {actionTarget === actionDialog.row.id
                                    ? actionDialog.action === "COMPLETE" ? "Completing..." : "Refunding..."
                                    : actionDialog.action === "COMPLETE" ? "Confirm Complete" : "Confirm Refund"}
                            </button>
                        </div>
                    </div>
                </div>
            )}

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
                        <select
                            value={draftFilters.paymentStatus}
                            onChange={(e) => setDraftFilters((prev) => ({ ...prev, paymentStatus: e.target.value }))}
                        >
                            <option value="">All payments</option>
                            <option value="SUCCESS">Success</option>
                            <option value="PAID">Paid</option>
                            <option value="REQUESTED">Requested</option>
                            <option value="PENDING">Pending</option>
                            <option value="FAILED">Failed</option>
                        </select>
                    </div>
                    <div className="filter-cell">
                        <label>Order Status</label>
                        <select
                            value={draftFilters.orderStatus}
                            onChange={(e) => setDraftFilters((prev) => ({ ...prev, orderStatus: e.target.value }))}
                        >
                            <option value="">All orders</option>
                            <option value="SOLD">Sold</option>
                            <option value="VERIFIED">Verified</option>
                            <option value="PENDING_VERIFICATION">Pending</option>
                        </select>
                    </div>
                    <div className="filter-cell">
                        <label>Payment Method</label>
                        <input
                            type="text"
                            placeholder="ESEWA, KHALTI"
                            value={draftFilters.paymentMethod}
                            onChange={(e) => setDraftFilters((prev) => ({ ...prev, paymentMethod: e.target.value }))}
                        />
                    </div>
                    <div className="filter-cell">
                        <label>Buyer</label>
                        <input
                            type="text"
                            placeholder="Buyer name"
                            value={draftFilters.buyer}
                            onChange={(e) => setDraftFilters((prev) => ({ ...prev, buyer: e.target.value }))}
                        />
                    </div>
                    <div className="filter-cell">
                        <label>Order Date</label>
                        <input
                            type="date"
                            value={draftFilters.orderDate}
                            onChange={(e) => setDraftFilters((prev) => ({ ...prev, orderDate: e.target.value }))}
                        />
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
                    {(loading ? new Array(10).fill(null) : filteredRows).map((row, idx) => {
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
                                            <button className="link-action" type="button" onClick={() => setViewTarget(row)}>
                                                View
                                            </button>
                                            {canComplete && (
                                                <button
                                                    className="link-action"
                                                    type="button"
                                                    disabled={row.id === actionTarget}
                                                    onClick={() => openActionDialog(row, "COMPLETE")}
                                                >
                                                    Complete
                                                </button>
                                            )}
                                            {canRefund && (
                                                <button
                                                    className="link-action danger"
                                                    type="button"
                                                    disabled={row.id === actionTarget}
                                                    onClick={() => openActionDialog(row, "REFUND")}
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

            <style>{`
        .modal-overlay {
          position: fixed;
          inset: 0;
          background: rgba(15, 23, 42, 0.45);
          backdrop-filter: blur(6px);
          display: flex;
          align-items: center;
          justify-content: center;
          z-index: 1000;
        }
        .modal {
          background: #fff;
          width: min(560px, 94vw);
          border-radius: 20px;
          padding: 24px;
          border: 1px solid #e5e7eb;
          box-shadow: 0 40px 80px rgba(15, 23, 42, 0.12);
        }
        .modal-sm {
          width: min(520px, 92vw);
        }
        .modal-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 12px;
        }
        .modal-body label {
          display: block;
          font-size: 12px;
          text-transform: uppercase;
          letter-spacing: 0.04em;
          color: #64748b;
        }
        .modal-body p {
          margin: 4px 0 14px;
          font-size: 15px;
          color: #0f172a;
        }
        .modal-copy {
          margin-bottom: 18px;
          line-height: 1.6;
        }
        .detail-grid {
          display: grid;
          grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
          gap: 10px 18px;
        }
        .form-field label {
          display: block;
          margin-bottom: 8px;
          font-size: 12px;
          text-transform: uppercase;
          letter-spacing: 0.04em;
          color: #64748b;
        }
        .form-field textarea {
          width: 100%;
          border: 1px solid #dbe3ef;
          border-radius: 12px;
          padding: 12px 14px;
          font-size: 14px;
          color: #0f172a;
          resize: vertical;
          min-height: 110px;
          outline: none;
        }
        .form-field textarea:focus {
          border-color: #94a3b8;
          box-shadow: 0 0 0 3px rgba(148, 163, 184, 0.15);
        }
        .modal-footer {
          display: flex;
          justify-content: flex-end;
          gap: 10px;
          margin-top: 10px;
        }
        .btn {
          padding: 10px 16px;
          font-size: 14px;
          border-radius: 10px;
          cursor: pointer;
          border: none;
        }
        .btn-primary {
          background: #111827;
          color: #fff;
        }
        .btn-danger {
          background: #ef4444;
          color: #fff;
        }
        .btn-cancel {
          background: #f3f4f6;
          color: #111827;
        }
        .close-btn {
          background: none;
          border: none;
          font-size: 24px;
          cursor: pointer;
        }
      `}</style>
        </>
    );
}
