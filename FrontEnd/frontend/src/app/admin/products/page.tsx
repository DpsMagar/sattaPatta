"use client";

import { useCallback, useEffect, useMemo, useState } from "react";
import { apiFetch, API_BASE } from "@/src/lib/api";
import type { AdminProduct, ProductAction } from "@/src/lib/types";

const humanize = (value: string) =>
    value.replace(/_/g, " ").toLowerCase().replace(/^\w/, (c) => c.toUpperCase());

const badgeClassForProductStatus = (status: string) => {
    if (status === "VERIFIED" || status === "SOLD") return "success";
    if (status === "PENDING_VERIFICATION") return "warning";
    if (status === "REMOVED") return "danger";
    return "gray";
};

const API_ORIGIN = API_BASE.replace(/\/api\/?$/, "");

const toLocalDate = (value: string) => {
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) return "";
    const month = String(date.getMonth() + 1).padStart(2, "0");
    const day = String(date.getDate()).padStart(2, "0");
    return `${date.getFullYear()}-${month}-${day}`;
};

const includesIgnoreCase = (value: string, query: string) =>
    value.toLowerCase().includes(query.trim().toLowerCase());

type ProductFilters = {
    listingType: string;
    status: string;
    category: string;
    gender: string;
    seller: string;
    createdDate: string;
};

const initialFilters: ProductFilters = {
    listingType: "",
    status: "",
    category: "",
    gender: "",
    seller: "",
    createdDate: "",
};

const FILTER_DEBOUNCE_MS = 300;

export default function ProductsPage() {
    const [rows, setRows] = useState<AdminProduct[]>([]);
    const [loading, setLoading] = useState(true);
    const [actionTarget, setActionTarget] = useState<number | null>(null);
    const [viewTarget, setViewTarget] = useState<AdminProduct | null>(null);
    const [error, setError] = useState<string | null>(null);
    const [draftFilters, setDraftFilters] = useState<ProductFilters>(initialFilters);
    const [appliedFilters, setAppliedFilters] = useState<ProductFilters>(initialFilters);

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

    useEffect(() => {
        const timeout = setTimeout(() => {
            setAppliedFilters(draftFilters);
        }, FILTER_DEBOUNCE_MS);
        return () => clearTimeout(timeout);
    }, [draftFilters]);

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

    const filteredRows = useMemo(() => {
        return rows.filter((row) => {
            if (appliedFilters.listingType && row.listingType !== appliedFilters.listingType) return false;
            if (appliedFilters.status && row.status !== appliedFilters.status) return false;
            if (appliedFilters.category && row.category !== appliedFilters.category) return false;
            if (appliedFilters.gender && (row.gender ?? "UNISEX") !== appliedFilters.gender) return false;
            if (appliedFilters.seller && !includesIgnoreCase(row.seller, appliedFilters.seller)) return false;
            return !appliedFilters.createdDate || toLocalDate(row.createdAt) === appliedFilters.createdDate;
        });
    }, [rows, appliedFilters]);

    return (
        <>
            {viewTarget && (
                <div className="modal-overlay">
                    <div className="modal">
                        <div className="modal-header">
                            <div>
                                <p className="eyebrow">Listing details</p>
                                <h2>Product #{viewTarget.id}</h2>
                            </div>
                            <button className="close-btn" onClick={() => setViewTarget(null)}>
                                ×
                            </button>
                        </div>
                        <div className="modal-body">
                            <div className="image-strip">
                                {viewTarget.primaryImage ? (
                                    <img
                                        src={`${API_ORIGIN}/images/uploads/${viewTarget.primaryImage}`}
                                        alt={viewTarget.title}
                                    />
                                ) : (
                                    <div className="image-fallback">No image</div>
                                )}
                                {viewTarget.secondaryImage && (
                                    <img
                                        src={`${API_ORIGIN}/images/uploads/${viewTarget.secondaryImage}`}
                                        alt={`${viewTarget.title} secondary`}
                                    />
                                )}
                            </div>
                            <div className="detail-grid">
                                <div>
                                    <label>Title</label>
                                    <p>{viewTarget.title}</p>
                                </div>
                                <div>
                                    <label>Seller</label>
                                    <p>{viewTarget.seller}</p>
                                </div>
                                <div>
                                    <label>Category</label>
                                    <p>{viewTarget.category}</p>
                                </div>
                                <div>
                                    <label>Gender</label>
                                    <p>{viewTarget.gender ?? "UNISEX"}</p>
                                </div>
                                <div>
                                    <label>Listing Type</label>
                                    <p>{viewTarget.listingType}</p>
                                </div>
                                <div>
                                    <label>Price</label>
                                    <p>Rs. {viewTarget.price?.toLocaleString("en-IN") ?? "-"}</p>
                                </div>
                                <div>
                                    <label>Status</label>
                                    <p>{humanize(viewTarget.status)}</p>
                                </div>
                                <div>
                                    <label>Created</label>
                                    <p>{new Date(viewTarget.createdAt).toLocaleString("en-IN")}</p>
                                </div>
                            </div>
                        </div>
                        <div className="modal-footer">
                            {viewTarget.status === "PENDING_VERIFICATION" && (
                                <>
                                    <button
                                        className="btn btn-primary"
                                        type="button"
                                        disabled={actionTarget === viewTarget.id}
                                        onClick={() => void handleAction(viewTarget.id, "APPROVE")}
                                    >
                                        {actionTarget === viewTarget.id ? "Approving..." : "Approve"}
                                    </button>
                                    <button
                                        className="btn btn-danger"
                                        type="button"
                                        disabled={actionTarget === viewTarget.id}
                                        onClick={() => void handleAction(viewTarget.id, "REJECT")}
                                    >
                                        {actionTarget === viewTarget.id ? "Rejecting..." : "Reject"}
                                    </button>
                                </>
                            )}
                            <button className="btn btn-cancel" type="button" onClick={() => setViewTarget(null)}>
                                Close
                            </button>
                        </div>
                    </div>
                </div>
            )}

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
                        <select
                            value={draftFilters.listingType}
                            onChange={(e) => setDraftFilters((prev) => ({ ...prev, listingType: e.target.value }))}
                        >
                            <option value="">All types</option>
                            <option value="SELL">Sell</option>
                            <option value="DONATE">Donate</option>
                        </select>
                    </div>
                    <div className="filter-cell">
                        <label>Status</label>
                        <select
                            value={draftFilters.status}
                            onChange={(e) => setDraftFilters((prev) => ({ ...prev, status: e.target.value }))}
                        >
                            <option value="">All status</option>
                            <option value="PENDING_VERIFICATION">Pending</option>
                            <option value="VERIFIED">Verified</option>
                            <option value="SOLD">Sold</option>
                            <option value="REMOVED">Removed</option>
                        </select>
                    </div>
                    <div className="filter-cell">
                        <label>Category</label>
                        <select
                            value={draftFilters.category}
                            onChange={(e) => setDraftFilters((prev) => ({ ...prev, category: e.target.value }))}
                        >
                            <option value="">All</option>
                            <option value="JACKET">Jacket</option>
                            <option value="SHOES">Shoes</option>
                            <option value="PANTS">Pants</option>
                            <option value="SHIRT">Shirt</option>
                            <option value="TSHIRT">T-Shirt</option>
                            <option value="SWEATER">Sweater</option>
                            <option value="DRESS">Dress</option>
                            <option value="SKIRT">Skirt</option>
                            <option value="ACCESSORY">Accessory</option>
                            <option value="OTHER">Other</option>
                        </select>
                    </div>
                    <div className="filter-cell">
                        <label>Gender</label>
                        <select
                            value={draftFilters.gender}
                            onChange={(e) => setDraftFilters((prev) => ({ ...prev, gender: e.target.value }))}
                        >
                            <option value="">All</option>
                            <option value="MALE">Male</option>
                            <option value="FEMALE">Female</option>
                            <option value="UNISEX">Unisex</option>
                        </select>
                    </div>
                    <div className="filter-cell">
                        <label>Seller</label>
                        <input
                            type="text"
                            placeholder="Search seller"
                            value={draftFilters.seller}
                            onChange={(e) => setDraftFilters((prev) => ({ ...prev, seller: e.target.value }))}
                        />
                    </div>
                    <div className="filter-cell">
                        <label>Created Date</label>
                        <input
                            type="date"
                            value={draftFilters.createdDate}
                            onChange={(e) => setDraftFilters((prev) => ({ ...prev, createdDate: e.target.value }))}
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
                        <th>Title</th>
                        <th>Category</th>
                        <th>Gender</th>
                        <th>Seller</th>
                        <th>Type</th>
                        <th>Price</th>
                        <th>Status</th>
                        <th>Created At</th>
                        <th>Action</th>
                    </tr>
                    </thead>
                    <tbody>
                    {(loading ? new Array(10).fill(null) : filteredRows).map((row, idx) => (
                        <tr key={row?.id ?? `loading-${idx}`}>
                            <td>{row?.id ?? "..."}</td>
                            <td>{row?.title ?? "..."}</td>
                            <td>{row?.category ?? "..."}</td>
                            <td>{row?.gender ?? "..."}</td>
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
                                        <button className="link-action" type="button" onClick={() => setViewTarget(row)}>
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
          width: min(640px, 94vw);
          border-radius: 20px;
          padding: 24px;
          border: 1px solid #e5e7eb;
          box-shadow: 0 40px 80px rgba(15, 23, 42, 0.12);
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
                        .image-strip {
          display: grid;
          grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
          gap: 12px;
          margin-bottom: 16px;
        }
        .image-strip img {
          width: 100%;
          height: 200px;
          object-fit: cover;
          border-radius: 12px;
          border: 1px solid #e5e7eb;
          background: #f8fafc;
        }
        .image-fallback {
          height: 200px;
          border-radius: 12px;
          border: 1px dashed #cbd5f5;
          display: flex;
          align-items: center;
          justify-content: center;
          color: #64748b;
          font-size: 13px;
          background: #f8fafc;
        }
        .detail-grid {
          display: grid;
          grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
          gap: 10px 18px;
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
