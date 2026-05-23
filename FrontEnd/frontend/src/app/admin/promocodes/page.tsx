"use client";

import { useCallback, useEffect, useMemo, useState } from "react";
import { API_BASE, apiJson } from "@/src/lib/api";
import type { AdminPromoCode } from "@/src/lib/types";

type PromoCodeForm = {
    code: string;
    title: string;
    description: string;
    promoType: "FREE_LISTING" | "TOKEN_CREDIT";
    tokenValue: string;
    freeListingCount: string;
    totalQuantity: string;
    perUserLimit: number;
    validFrom: string;
    validUntil: string;
    active: boolean;
    imageFile: File | null;
};

const initialForm: PromoCodeForm = {
    code: "",
    title: "",
    description: "",
    promoType: "TOKEN_CREDIT",
    tokenValue: "1",
    freeListingCount: "1",
    totalQuantity: "",
    perUserLimit: 1,
    validFrom: "",
    validUntil: "",
    active: true,
    imageFile: null,
};

const API_ORIGIN = API_BASE.replace(/\/api\/?$/, "");

const resolveImageUrl = (value?: string | null) => {
    if (!value) return null;
    if (value.startsWith("http://") || value.startsWith("https://")) return value;
    if (value.startsWith("/")) return `${API_ORIGIN}${value}`;
    return `${API_ORIGIN}/images/uploads/${value}`;
};

const onlyDigits = (value: string) => value.replace(/\D/g, "");

export default function PromoCodesPage() {
    const [rows, setRows] = useState<AdminPromoCode[]>([]);
    const [form, setForm] = useState<PromoCodeForm>(initialForm);
    const [editingId, setEditingId] = useState<number | null>(null);
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [togglingId, setTogglingId] = useState<number | null>(null);
    const [isModalOpen, setIsModalOpen] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [success, setSuccess] = useState<string | null>(null);

    const loadPromoCodes = useCallback(async () => {
        setLoading(true);
        setError(null);
        try {
            const payload = await apiJson<AdminPromoCode[]>("/admin/promocodes");
            setRows(payload);
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to load promo codes");
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => {
        void loadPromoCodes();
    }, [loadPromoCodes]);

    const closeModal = () => {
        if (saving) return;
        setIsModalOpen(false);
        setForm(initialForm);
        setEditingId(null);
    };

    const openCreateModal = () => {
        setError(null);
        setSuccess(null);
        setEditingId(null);
        setForm(initialForm);
        setIsModalOpen(true);
    };

    const openEditModal = (row: AdminPromoCode) => {
        setError(null);
        setSuccess(null);
        setEditingId(row.id);
        setForm({
            code: row.code ?? "",
            title: row.title ?? "",
            description: row.description ?? "",
            promoType: row.promoType ?? "TOKEN_CREDIT",
            tokenValue: row.tokenValue == null ? "1" : String(row.tokenValue),
            freeListingCount: row.freeListingCount == null ? "1" : String(row.freeListingCount),
            totalQuantity: row.totalQuantity == null ? "" : String(row.totalQuantity),
            perUserLimit: row.perUserLimit ?? 1,
            validFrom: row.validFrom ? toDateTimeLocal(row.validFrom) : "",
            validUntil: row.validUntil ? toDateTimeLocal(row.validUntil) : "",
            active: Boolean(row.active),
            imageFile: null,
        });
        setIsModalOpen(true);
    };

    const handleSubmit = async () => {
        setSaving(true);
        setError(null);
        setSuccess(null);
        try {
            if (!form.code.trim()) throw new Error("Promo code is required.");
            if (!form.title.trim()) throw new Error("Title is required.");
            if (form.promoType === "TOKEN_CREDIT" && Number(form.tokenValue) < 1) {
                throw new Error("Token value must be at least 1.");
            }
            if (form.promoType === "FREE_LISTING" && Number(form.freeListingCount) < 1) {
                throw new Error("Free listing count must be at least 1.");
            }
            if (form.totalQuantity && Number(form.totalQuantity) < 1) {
                throw new Error("Total quantity must be at least 1.");
            }
            if (form.perUserLimit < 1) throw new Error("Per user limit must be at least 1.");
            if (form.validFrom && form.validUntil && new Date(form.validUntil) < new Date(form.validFrom)) {
                throw new Error("Valid until must be after valid from.");
            }

            const body = new FormData();
            body.append("code", form.code.trim());
            body.append("title", form.title.trim());
            body.append("description", form.description.trim());
            body.append("promoType", form.promoType);
            if (form.promoType === "TOKEN_CREDIT") body.append("tokenValue", form.tokenValue);
            if (form.promoType === "FREE_LISTING") body.append("freeListingCount", form.freeListingCount);
            if (form.totalQuantity) body.append("totalQuantity", form.totalQuantity);
            body.append("perUserLimit", String(form.perUserLimit));
            if (form.validFrom) body.append("validFrom", form.validFrom);
            if (form.validUntil) body.append("validUntil", form.validUntil);
            body.append("active", String(form.active));
            if (form.imageFile) body.append("imageFile", form.imageFile);

            await apiJson<AdminPromoCode>(editingId == null ? "/admin/promocodes" : `/admin/promocodes/${editingId}`, {
                method: editingId == null ? "POST" : "PUT",
                body,
            });
            setSuccess(editingId == null ? "Promo code created successfully." : "Promo code updated successfully.");
            setForm(initialForm);
            setEditingId(null);
            setIsModalOpen(false);
            await loadPromoCodes();
        } catch (err) {
            setError(err instanceof Error ? err.message : `Unable to ${editingId == null ? "create" : "update"} promo code`);
        } finally {
            setSaving(false);
        }
    };

    const toggleStatus = async (row: AdminPromoCode) => {
        setTogglingId(row.id);
        setError(null);
        setSuccess(null);
        try {
            await apiJson<AdminPromoCode>(`/admin/promocodes/${row.id}`, {
                method: "PATCH",
                body: JSON.stringify({ active: !row.active }),
            });
            setSuccess(`Promo code ${row.active ? "disabled" : "enabled"} successfully.`);
            await loadPromoCodes();
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to update promo code");
        } finally {
            setTogglingId(null);
        }
    };

    const summary = useMemo(() => {
        return rows.reduce(
            (acc, row) => {
                acc.codes += 1;
                acc.issued += row.totalIssuedTokens ?? 0;
                acc.remaining += row.totalRemainingTokens ?? 0;
                acc.used += row.totalUsedTokens ?? 0;
                acc.issuedFreeListings += row.totalIssuedFreeListings ?? 0;
                acc.remainingFreeListings += row.totalRemainingFreeListings ?? 0;
                return acc;
            },
            { codes: 0, issued: 0, remaining: 0, used: 0, issuedFreeListings: 0, remainingFreeListings: 0 },
        );
    }, [rows]);

    return (
        <>
            {isModalOpen && (
                <div className="modal-overlay">
                    <div className="modal promo-modal">
                        <div className="modal-header">
                            <div>
                                <p className="eyebrow">Promo setup</p>
                                <h2>{editingId == null ? "Add Promo Code" : "Edit Promo Code"}</h2>
                            </div>
                            <button className="close-btn" onClick={closeModal} disabled={saving}>
                                x
                            </button>
                        </div>
                        <div className="modal-body">
                            <div className="promo-form-grid">
                                <div className="field-row">
                                    <label>Code<span className="required-star">*</span></label>
                                    <input
                                        value={form.code}
                                        placeholder="NEWUSER25"
                                        maxLength={50}
                                        required
                                        onChange={(e) => setForm((prev) => ({ ...prev, code: e.target.value.toUpperCase() }))}
                                    />
                                </div>
                                <div className="field-row">
                                    <label>Title<span className="required-star">*</span></label>
                                    <input
                                        value={form.title}
                                        placeholder="New user promo"
                                        maxLength={120}
                                        required
                                        onChange={(e) => setForm((prev) => ({ ...prev, title: e.target.value }))}
                                    />
                                </div>
                                <div className="field-row promo-field-wide">
                                    <label>Description</label>
                                    <textarea
                                        rows={3}
                                        value={form.description}
                                        placeholder="Optional internal note or campaign description"
                                        maxLength={500}
                                        onChange={(e) => setForm((prev) => ({ ...prev, description: e.target.value }))}
                                    />
                                </div>
                                <div className="field-row">
                                    <label>Promo Type<span className="required-star">*</span></label>
                                    <select
                                        value={form.promoType}
                                        required
                                        onChange={(e) =>
                                            setForm((prev) => ({
                                                ...prev,
                                                promoType: e.target.value as PromoCodeForm["promoType"],
                                            }))
                                        }
                                    >
                                        <option value="TOKEN_CREDIT">Token Credit</option>
                                        <option value="FREE_LISTING">Free Listing</option>
                                    </select>
                                </div>
                                <div className="field-row promo-field-wide">
                                    <label>Promo Image</label>
                                    <input
                                        type="file"
                                        accept="image/*"
                                        onChange={(e) => setForm((prev) => ({ ...prev, imageFile: e.target.files?.[0] ?? null }))}
                                    />
                                </div>
                                {form.promoType === "TOKEN_CREDIT" ? (
                                    <div className="field-row">
                                        <label>Token Value<span className="required-star">*</span></label>
                                        <input
                                            type="text"
                                            inputMode="numeric"
                                            pattern="[0-9]*"
                                            value={form.tokenValue}
                                            required
                                            onChange={(e) => setForm((prev) => ({ ...prev, tokenValue: onlyDigits(e.target.value) }))}
                                        />
                                    </div>
                                ) : (
                                    <div className="field-row">
                                        <label>Free Listing Count<span className="required-star">*</span></label>
                                        <input
                                            type="text"
                                            inputMode="numeric"
                                            pattern="[0-9]*"
                                            value={form.freeListingCount}
                                            required
                                            onChange={(e) => setForm((prev) => ({ ...prev, freeListingCount: onlyDigits(e.target.value) }))}
                                        />
                                    </div>
                                )}
                                <div className="field-row">
                                    <label>Total Quantity</label>
                                    <input
                                        type="text"
                                        inputMode="numeric"
                                        pattern="[0-9]*"
                                        placeholder="Blank = unlimited"
                                        value={form.totalQuantity}
                                        onChange={(e) => setForm((prev) => ({ ...prev, totalQuantity: onlyDigits(e.target.value) }))}
                                    />
                                </div>
                                <div className="field-row">
                                    <label>Per User Limit<span className="required-star">*</span></label>
                                    <input
                                        type="text"
                                        inputMode="numeric"
                                        pattern="[0-9]*"
                                        value={form.perUserLimit}
                                        required
                                        onChange={(e) => setForm((prev) => ({ ...prev, perUserLimit: Number(onlyDigits(e.target.value) || 0) }))}
                                    />
                                </div>
                                <div className="field-row">
                                    <label>Valid From</label>
                                    <input
                                        type="datetime-local"
                                        value={form.validFrom}
                                        onChange={(e) => setForm((prev) => ({ ...prev, validFrom: e.target.value }))}
                                    />
                                </div>
                                <div className="field-row">
                                    <label>Valid Until</label>
                                    <input
                                        type="datetime-local"
                                        value={form.validUntil}
                                        onChange={(e) => setForm((prev) => ({ ...prev, validUntil: e.target.value }))}
                                    />
                                </div>
                            </div>
                            <div className="switch-row">
                                <span>Active on creation</span>
                                <input
                                    type="checkbox"
                                    checked={form.active}
                                    onChange={(e) => setForm((prev) => ({ ...prev, active: e.target.checked }))}
                                />
                            </div>
                        </div>
                        <div className="modal-footer">
                            <button
                                className="flex-c-m stext-106 cl6 size-105 bor4 pointer hov-btn3 trans-04 promo-btn"
                                type="button"
                                onClick={closeModal}
                                disabled={saving}
                            >
                                Cancel
                            </button>
                            <button
                                className="flex-c-m stext-101 cl0 size-101 bg1 bor1 hov-btn1 p-lr-15 trans-04 promo-btn"
                                type="button"
                                onClick={() => void handleSubmit()}
                                disabled={saving}
                            >
                                {saving ? (editingId == null ? "Creating..." : "Saving...") : (editingId == null ? "Create Promo Code" : "Save Changes")}
                            </button>
                        </div>
                    </div>
                </div>
            )}

            <div className="panel-head">
                <div>
                    <h1>Promo Codes</h1>
                    <p className="panel-sub">Create and manage both free-listing promos and token-credit promos.</p>
                </div>
                <div className="panel-tools">
                    <button
                        className="flex-c-m stext-106 cl6 size-105 bor4 pointer hov-btn3 trans-04 promo-btn"
                        onClick={() => void loadPromoCodes()}
                        disabled={loading}
                    >
                        Refresh
                    </button>
                    <button
                        className="flex-c-m stext-101 cl0 size-101 bg1 bor1 hov-btn1 p-lr-15 trans-04 promo-btn"
                        onClick={openCreateModal}
                    >
                        Add Promo Code
                    </button>
                </div>
            </div>

            {error && <div className="notice-error">{error}</div>}
            {success && <div className="notice-success">{success}</div>}

            <section className="summary-grid promo-summary-grid">
                <article className="settings-card promo-metric-card">
                    <h2>Total Codes</h2>
                    <p>{summary.codes.toLocaleString("en-IN")}</p>
                </article>
                <article className="settings-card promo-metric-card">
                    <h2>Issued Tokens</h2>
                    <p>{summary.issued.toLocaleString("en-IN")}</p>
                </article>
                <article className="settings-card promo-metric-card">
                    <h2>Remaining Tokens</h2>
                    <p>{summary.remaining.toLocaleString("en-IN")}</p>
                </article>
                <article className="settings-card promo-metric-card">
                    <h2>Issued Free Listings</h2>
                    <p>{summary.issuedFreeListings.toLocaleString("en-IN")}</p>
                </article>
            </section>

            <section className="ops-table-wrap">
                <table className="ops-table">
                    <thead>
                    <tr>
                        <th>Code</th>
                        <th>Title</th>
                        <th>Image</th>
                        <th>Type</th>
                        <th>Benefit</th>
                        <th>Claims</th>
                        <th>Remaining Qty</th>
                        <th>Remaining Benefit</th>
                        <th>Valid Until</th>
                        <th>Status</th>
                        <th>Action</th>
                    </tr>
                    </thead>
                    <tbody>
                    {(loading ? new Array(6).fill(null) : rows).map((row, idx) => (
                        <tr key={row?.id ?? `promo-loading-${idx}`}>
                            <td>{row?.code ?? "..."}</td>
                            <td>
                                <div>{row?.title ?? "..."}</div>
                                {row?.description && <small>{row.description}</small>}
                            </td>
                            <td>
                                {row && resolveImageUrl(row.image) ? (
                                    <img className="promo-thumb" src={resolveImageUrl(row.image) ?? ""} alt={row.title} />
                                ) : (
                                    <div className="promo-thumb promo-thumb-placeholder">No image</div>
                                )}
                            </td>
                            <td>
                                <span className="badge gray">{row?.promoType === "FREE_LISTING" ? "Free Listing" : row?.promoType === "TOKEN_CREDIT" ? "Token Credit" : "..."}</span>
                            </td>
                            <td>
                                {row
                                    ? row.promoType === "FREE_LISTING"
                                        ? `${row.freeListingCount ?? 0} free listing${(row.freeListingCount ?? 0) === 1 ? "" : "s"}`
                                        : `${row.tokenValue?.toLocaleString("en-IN") ?? 0} tokens`
                                    : "..."}
                            </td>
                            <td>{row ? `${row.collectedCount} / ${row.totalQuantity ?? "Unlimited"}` : "..."}</td>
                            <td>{row ? row.remainingQuantity ?? "Unlimited" : "..."}</td>
                            <td>
                                {row
                                    ? row.promoType === "FREE_LISTING"
                                        ? `${row.totalRemainingFreeListings ?? 0} free listing${(row.totalRemainingFreeListings ?? 0) === 1 ? "" : "s"}`
                                        : `${row.totalRemainingTokens?.toLocaleString("en-IN") ?? 0} tokens`
                                    : "..."}
                            </td>
                            <td>{row?.validUntil ? new Date(row.validUntil).toLocaleString("en-IN") : "No expiry"}</td>
                            <td>
                                {row ? (
                                    <span className={`badge ${row.active ? "success" : "danger"}`}>
                                        {row.active ? "Active" : "Inactive"}
                                    </span>
                                ) : (
                                    <span className="badge gray">Loading</span>
                                )}
                            </td>
                            <td>
                                {row ? (
                                    <div className="promo-actions">
                                        <button
                                            className="flex-c-m stext-106 cl6 size-105 bor4 pointer hov-btn3 trans-04 promo-btn promo-row-btn"
                                            type="button"
                                            onClick={() => openEditModal(row)}
                                        >
                                            Edit
                                        </button>
                                        <button
                                            className="flex-c-m stext-106 cl6 size-105 bor4 pointer hov-btn3 trans-04 promo-btn promo-row-btn"
                                            type="button"
                                            disabled={togglingId === row.id}
                                            onClick={() => void toggleStatus(row)}
                                        >
                                            {togglingId === row.id ? "Saving..." : row.active ? "Disable" : "Enable"}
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

            <style>{`
                .promo-summary-grid {
                    margin-bottom: 16px;
                }
                .promo-btn {
                    white-space: nowrap;
                }
                .promo-row-btn {
                    min-width: 104px;
                    min-height: 36px;
                    padding: 0 14px;
                    font-size: 13px;
                }
                .promo-metric-card {
                    min-height: 120px;
                    display: flex;
                    flex-direction: column;
                    justify-content: space-between;
                }
                .promo-metric-card h2 {
                    margin-bottom: 6px;
                }
                .promo-metric-card p {
                    margin: 0;
                    font-size: 30px;
                    line-height: 1;
                    font-weight: 800;
                    color: #14213d;
                }
                .ops-table small {
                    display: block;
                    margin-top: 4px;
                    color: #6b7a90;
                    line-height: 1.4;
                }
                .promo-thumb {
                    width: 64px;
                    height: 64px;
                    border-radius: 12px;
                    object-fit: cover;
                    border: 1px solid #e5e7eb;
                    display: block;
                    background: #f8fafc;
                }
                .promo-thumb-placeholder {
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    color: #64748b;
                    font-size: 11px;
                    font-weight: 600;
                }
                .promo-actions {
                    display: flex;
                    align-items: center;
                    gap: 10px;
                    flex-wrap: wrap;
                }
                .promo-modal {
                    width: min(760px, 96vw);
                    max-height: min(720px, calc(100vh - 40px));
                    display: flex;
                    flex-direction: column;
                }
                .promo-form-grid {
                    display: grid;
                    grid-template-columns: repeat(2, minmax(180px, 1fr));
                    gap: 12px 14px;
                }
                .promo-field-wide {
                    grid-column: 1 / -1;
                }
                .modal-overlay {
                    position: fixed;
                    inset: 0;
                    background: rgba(15, 23, 42, 0.45);
                    backdrop-filter: blur(6px);
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    z-index: 1000;
                    padding: 20px;
                }
                .modal {
                    background: #fff;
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
                .modal-body {
                    display: grid;
                    gap: 12px;
                    overflow-y: auto;
                    padding-right: 4px;
                }
                .modal-footer {
                    flex-shrink: 0;
                    display: flex;
                    justify-content: flex-end;
                    gap: 10px;
                    margin-top: 16px;
                }
                .close-btn {
                    width: 40px;
                    height: 40px;
                    border-radius: 999px;
                    border: 1px solid #d8e0ec;
                    background: #fff;
                    color: #445266;
                    font-size: 20px;
                    line-height: 1;
                    cursor: pointer;
                    transition: background 0.4s ease;
                }
                .close-btn:hover:not(:disabled) {
                    background: #f8fafc;
                }
                @media (max-width: 760px) {
                    .promo-form-grid {
                        grid-template-columns: 1fr;
                    }
                    .promo-field-wide {
                        grid-column: auto;
                    }
                    .modal-footer {
                        flex-direction: column-reverse;
                    }
                    .promo-btn {
                        width: 100%;
                    }
                }
            `}</style>
        </>
    );
}

const toDateTimeLocal = (value: string) => {
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) {
        return "";
    }
    const pad = (part: number) => String(part).padStart(2, "0");
    return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}`;
};
