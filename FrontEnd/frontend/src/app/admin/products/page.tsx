"use client";

import { useCallback, useEffect, useState } from "react";
import { apiFetch } from "@/src/lib/api";
import type { AdminProduct, ProductAction } from "@/src/lib/types";

const humanize = (value: string) =>
    value.replace(/_/g, " ").toLowerCase().replace(/^\w/, (c) => c.toUpperCase());

const badgeClassForProductStatus = (status: string) => {
    if (status === "VERIFIED" || status === "SOLD") return "success";
    if (status === "PENDING_VERIFICATION") return "warning";
    if (status === "REMOVED") return "danger";
    return "gray";
};

export default function ProductsPage() {
    const [rows, setRows] = useState<AdminProduct[]>([]);
    const [loading, setLoading] = useState(true);
    const [actionTarget, setActionTarget] = useState<number | null>(null);
    const [error, setError] = useState<string | null>(null);

    const loadProducts = useCallback(async () => {
        setLoading(true);
        setError(null);
        try {
            const res = await apiFetch("/admin/products");
            const payload: AdminProduct[] = await res.json();
            setRows(payload);
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to load products");
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => {
        void loadProducts();
    }, [loadProducts]);

    const handleAction = useCallback(async (id: number, action: ProductAction) => {
        setActionTarget(id);
        setError(null);
        try {
            await apiFetch(`/admin/products/${id}`, {
                method: "PATCH",
                body: JSON.stringify({ action }),
            });
            await loadProducts();
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to update product");
        } finally {
            setActionTarget(null);
        }
    }, [loadProducts]);

    return (
        <>
            <div className="panel-head">
                <div>
                    <h1>Products Registry</h1>
                    <p className="panel-sub">Track listings and approve pending verification requests.</p>
                </div>
                <div className="panel-tools">
                    <button className="ops-btn-line" onClick={() => void loadProducts()}>Refresh</button>
                </div>
            </div>

            {error && <div className="notice-error">{error}</div>}

            <section className="filter-strip">
                <div className="filter-grid">
                    <div className="filter-cell">
                        <label>Listing Type</label>
                        <select defaultValue="">
                            <option value="">All types</option>
                            <option value="SELL">Sell</option>
                            <option value="DONATE">Donate</option>
                        </select>
                    </div>
                    <div className="filter-cell">
                        <label>Status</label>
                        <select defaultValue="">
                            <option value="">All status</option>
                            <option value="PENDING_VERIFICATION">Pending</option>
                            <option value="VERIFIED">Verified</option>
                            <option value="SOLD">Sold</option>
                            <option value="REMOVED">Removed</option>
                        </select>
                    </div>
                    <div className="filter-cell">
                        <label>Category</label>
                        <input type="text" placeholder="Search category" />
                    </div>
                    <div className="filter-cell">
                        <label>Seller</label>
                        <input type="text" placeholder="Search seller" />
                    </div>
                    <div className="filter-cell">
                        <label>Created Date</label>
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
                        <th>Title</th>
                        <th>Category</th>
                        <th>Seller</th>
                        <th>Type</th>
                        <th>Price</th>
                        <th>Status</th>
                        <th>Created At</th>
                        <th>Action</th>
                    </tr>
                    </thead>
                    <tbody>
                    {(loading ? new Array(10).fill(null) : rows).map((row, idx) => (
                        <tr key={row?.id ?? `loading-${idx}`}>
                            <td>{row?.id ?? "..."}</td>
                            <td>{row?.title ?? "..."}</td>
                            <td>{row?.category ?? "..."}</td>
                            <td>{row?.seller ?? "..."}</td>
                            <td>{row?.listingType ?? "..."}</td>
                            <td>{row ? `Rs. ${row.price?.toLocaleString("en-IN") ?? "-"}` : "..."}</td>
                            <td>
                                {row ? (
                                    <span className={`badge ${badgeClassForProductStatus(row.status)}`}>
                                        {humanize(row.status)}
                                    </span>
                                ) : (
                                    <span className="badge gray">Loading</span>
                                )}
                            </td>
                            <td>
                                {row
                                    ? new Date(row.createdAt).toLocaleDateString("en-IN", {
                                        year: "numeric",
                                        month: "2-digit",
                                        day: "2-digit",
                                    })
                                    : "..."}
                            </td>
                            <td>
                                {row ? (
                                    <div className="table-actions">
                                        <button className="link-action" type="button" onClick={() => alert(`Viewing details for #${row.id}`)}>
                                            View
                                        </button>
                                        {row.status === "PENDING_VERIFICATION" && (
                                            <>
                                                <button
                                                    className="link-action"
                                                    type="button"
                                                    disabled={actionTarget === row.id}
                                                    onClick={() => void handleAction(row.id, "APPROVE")}
                                                >
                                                    Approve
                                                </button>
                                                <button
                                                    className="link-action danger"
                                                    type="button"
                                                    disabled={actionTarget === row.id}
                                                    onClick={() => void handleAction(row.id, "REJECT")}
                                                >
                                                    Reject
                                                </button>
                                            </>
                                        )}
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
        </>
    );
}
