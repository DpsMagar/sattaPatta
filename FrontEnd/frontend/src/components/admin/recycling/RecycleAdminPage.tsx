"use client";

import { useCallback, useEffect, useMemo, useState } from "react";
import { apiJson } from "@/src/lib/api";
import { buildImageUrl } from "@/src/lib/imageUrl";
import type { AdminRecycle, AdminRecycleReport, RecycleStatus } from "@/src/lib/types";

const statusLabels: Record<RecycleStatus, string> = {
    REQUESTED: "Requested",
    PICKUP_PENDING: "Pickup pending",
    RECYCLING_PENDING: "Recycle pending",
    COMPLETED: "Completed",
    REJECTED: "Rejected",
    CANCELLED: "Cancelled",
};

const statusBadgeClass = (status: RecycleStatus) => {
    if (status === "COMPLETED") return "success";
    if (status === "REJECTED" || status === "CANCELLED") return "danger";
    if (status === "REQUESTED") return "neutral";
    return "warning";
};

const formatDate = (value?: string | null) => {
    if (!value) return "-";
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) return value;
    return date.toLocaleDateString("en-IN", { day: "2-digit", month: "short", year: "numeric" });
};

const onlyDigits = (value: string) => value.replace(/\D/g, "");

type RecycleAction = "APPROVE" | "REJECT" | "MARK_PICKED_UP" | "MARK_RECYCLED";

type RecycleAdminPageProps = {
    title: string;
    description: string;
    status?: RecycleStatus;
    report?: boolean;
};

type EditDraft = {
    creditsAwarded: string;
    itemCount: string;
    approximateWeightKg: string;
    itemCondition: string;
    notes: string;
    adminNotes: string;
};

const toDraft = (row: AdminRecycle): EditDraft => ({
    creditsAwarded: String(row.creditsAwarded ?? 0),
    itemCount: String(row.itemCount ?? ""),
    approximateWeightKg: String(row.approximateWeightKg ?? ""),
    itemCondition: row.itemCondition ?? "",
    notes: row.notes ?? "",
    adminNotes: row.adminNotes ?? "",
});

const statusActions = (status: RecycleStatus): Array<{ action: RecycleAction; label: string; tone?: "danger" }> => {
    switch (status) {
        case "REQUESTED":
            return [
                { action: "APPROVE", label: "Approve" },
                { action: "REJECT", label: "Reject", tone: "danger" },
            ];
        case "PICKUP_PENDING":
            return [{ action: "MARK_PICKED_UP", label: "Mark Picked Up" }];
        case "RECYCLING_PENDING":
            return [{ action: "MARK_RECYCLED", label: "Mark Recycled" }];
        default:
            return [];
    }
};

export default function RecycleAdminPage({ title, description, status, report = false }: RecycleAdminPageProps) {
    const [rows, setRows] = useState<AdminRecycle[]>([]);
    const [reportData, setReportData] = useState<AdminRecycleReport | null>(null);
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState<number | null>(null);
    const [error, setError] = useState<string | null>(null);
    const [viewTarget, setViewTarget] = useState<AdminRecycle | null>(null);
    const [editTarget, setEditTarget] = useState<AdminRecycle | null>(null);
    const [draft, setDraft] = useState<EditDraft | null>(null);

    const loadData = useCallback(async () => {
        setLoading(true);
        setError(null);
        try {
            if (report) {
                const payload = await apiJson<AdminRecycleReport>("/admin/recycling/report");
                setReportData(payload);
                setRows(payload.recentRecycling ?? []);
            } else {
                const query = status ? `?status=${status}` : "";
                setRows(await apiJson<AdminRecycle[]>(`/admin/recycling${query}`));
            }
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to load recycle requests");
        } finally {
            setLoading(false);
        }
    }, [report, status]);

    useEffect(() => {
        void loadData();
    }, [loadData]);

    const summary = useMemo(() => {
        if (reportData) {
            return [
                { label: "Total Requests", value: reportData.totalRequests },
                { label: "Pickup Pending", value: reportData.pickupPending },
                { label: "Recycle Pending", value: reportData.recyclingPending },
                { label: "Estimated Credits", value: reportData.estimatedCredits },
            ];
        }
        return [
            { label: "Visible Requests", value: rows.length },
            { label: "Total Items", value: rows.reduce((sum, row) => sum + (row.itemCount ?? 0), 0) },
            { label: "Weight Kg", value: rows.reduce((sum, row) => sum + (row.approximateWeightKg ?? 0), 0) },
            { label: "Credits", value: rows.reduce((sum, row) => sum + (row.creditsAwarded ?? 0), 0) },
        ];
    }, [reportData, rows]);

    const imageUrl = (row: AdminRecycle) => buildImageUrl(row.primaryImage);

    const openEdit = (row: AdminRecycle) => {
        setEditTarget(row);
        setDraft(toDraft(row));
        setError(null);
    };

    const closeEdit = () => {
        if (saving !== null) return;
        setEditTarget(null);
        setDraft(null);
    };

    const runAction = async (row: AdminRecycle, action: RecycleAction) => {
        setSaving(row.id);
        setError(null);
        try {
            const updated = await apiJson<AdminRecycle>(`/admin/recycling/${row.id}/actions`, {
                method: "POST",
                body: JSON.stringify({ action }),
            });
            setViewTarget((current) => (current?.id === updated.id ? updated : current));
            setEditTarget((current) => (current?.id === updated.id ? updated : current));
            await loadData();
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to update recycle status");
        } finally {
            setSaving(null);
        }
    };

    const saveEdit = async () => {
        if (!editTarget || !draft) return;
        setSaving(editTarget.id);
        setError(null);
        try {
            const updated = await apiJson<AdminRecycle>(`/admin/recycling/${editTarget.id}`, {
                method: "PATCH",
                body: JSON.stringify({
                    creditsAwarded: Number(draft.creditsAwarded || 0),
                    itemCount: draft.itemCount ? Number(draft.itemCount) : null,
                    approximateWeightKg: draft.approximateWeightKg ? Number(draft.approximateWeightKg) : null,
                    itemCondition: draft.itemCondition,
                    notes: draft.notes,
                    adminNotes: draft.adminNotes,
                }),
            });
            setRows((current) => current.map((row) => (row.id === updated.id ? updated : row)));
            setViewTarget((current) => (current?.id === updated.id ? updated : current));
            closeEdit();
            if (report) {
                await loadData();
            }
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to update recycle request");
        } finally {
            setSaving(null);
        }
    };

    return (
        <>
            {viewTarget && (
                <div className="modal-overlay">
                    <div className="modal recycle-modal">
                        <div className="modal-header">
                            <div>
                                <p className="eyebrow">Recycle details</p>
                                <h2>Recycle #{viewTarget.id}</h2>
                            </div>
                            <button className="close-btn" onClick={() => setViewTarget(null)}>x</button>
                        </div>
                        <div className="modal-body">
                            <div className="recycle-media">
                                {imageUrl(viewTarget) ? <img src={imageUrl(viewTarget) ?? ""} alt="Recycle item" /> : <div>No image</div>}
                            </div>
                            <div className="detail-grid">
                                <div><label>Recycler</label><p>{viewTarget.recyclerName}</p></div>
                                <div><label>Phone</label><p>{viewTarget.recyclerPhone ?? "-"}</p></div>
                                <div><label>Items</label><p>{viewTarget.itemCount ?? "-"}</p></div>
                                <div><label>Weight</label><p>{viewTarget.approximateWeightKg ?? "-"} kg</p></div>
                                <div><label>Status</label><p>{statusLabels[viewTarget.status]}</p></div>
                                <div><label>Credits</label><p>{viewTarget.creditsAwarded ?? 0}</p></div>
                                <div style={{ gridColumn: "1 / -1" }}><label>Title</label><p>{viewTarget.title}</p></div>
                                <div style={{ gridColumn: "1 / -1" }}><label>Description</label><p>{viewTarget.description ?? "-"}</p></div>
                                <div style={{ gridColumn: "1 / -1" }}><label>Condition</label><p>{viewTarget.itemCondition ?? "-"}</p></div>
                                <div style={{ gridColumn: "1 / -1" }}><label>User Notes</label><p>{viewTarget.notes ?? "-"}</p></div>
                                <div style={{ gridColumn: "1 / -1" }}><label>Admin Notes</label><p>{viewTarget.adminNotes ?? "-"}</p></div>
                            </div>
                        </div>
                        <div className="modal-footer">
                            {statusActions(viewTarget.status).map((item) => (
                                <button key={item.action} className={`btn ${item.tone === "danger" ? "btn-danger" : "btn-secondary"}`} disabled={saving === viewTarget.id} onClick={() => void runAction(viewTarget, item.action)}>
                                    {item.label}
                                </button>
                            ))}
                            <button className="btn btn-primary" onClick={() => openEdit(viewTarget)}>Edit</button>
                            <button className="btn btn-cancel" onClick={() => setViewTarget(null)}>Close</button>
                        </div>
                    </div>
                </div>
            )}

            {editTarget && draft && (
                <div className="modal-overlay">
                    <div className="modal recycle-modal">
                        <div className="modal-header">
                            <div>
                                <p className="eyebrow">Edit recycle</p>
                                <h2>Recycle #{editTarget.id}</h2>
                            </div>
                            <button className="close-btn" onClick={closeEdit}>x</button>
                        </div>
                        <div className="modal-body">
                            <div className="recycle-edit-grid">
                                <label>Status<input value={statusLabels[editTarget.status]} readOnly /></label>
                                <label>Credits<input type="text" inputMode="numeric" value={draft.creditsAwarded} onChange={(event) => setDraft({ ...draft, creditsAwarded: onlyDigits(event.target.value) })} /></label>
                                <label>Item Count<input type="text" inputMode="numeric" value={draft.itemCount} onChange={(event) => setDraft({ ...draft, itemCount: onlyDigits(event.target.value) })} /></label>
                                <label>Approx. Weight Kg<input type="number" min="0.1" step="0.1" value={draft.approximateWeightKg} onChange={(event) => setDraft({ ...draft, approximateWeightKg: event.target.value })} /></label>
                                <label className="wide">Condition<input maxLength={120} value={draft.itemCondition} onChange={(event) => setDraft({ ...draft, itemCondition: event.target.value })} /></label>
                                <label className="wide">User Notes<textarea maxLength={800} value={draft.notes} onChange={(event) => setDraft({ ...draft, notes: event.target.value })} /></label>
                                <label className="wide">Admin Notes<textarea maxLength={800} value={draft.adminNotes} onChange={(event) => setDraft({ ...draft, adminNotes: event.target.value })} /></label>
                            </div>
                        </div>
                        <div className="modal-footer">
                            <button className="btn btn-cancel" onClick={closeEdit}>Cancel</button>
                            <button className="btn btn-primary" disabled={saving === editTarget.id} onClick={saveEdit}>
                                {saving === editTarget.id ? "Saving..." : "Save Changes"}
                            </button>
                        </div>
                    </div>
                </div>
            )}

            <div className="panel-head">
                <div>
                    <p className="eyebrow">Recycle</p>
                    <h1>{title}</h1>
                    <p className="panel-sub">{description}</p>
                </div>
                <div className="panel-tools">
                    <button className="ops-btn-line" onClick={() => void loadData()}>Refresh</button>
                </div>
            </div>

            {error && <div className="notice-error">{error}</div>}

            <section className="summary-grid">
                {summary.map((item) => (
                    <div className="summary-card" key={item.label}>
                        <strong>{typeof item.value === "number" ? item.value.toLocaleString("en-IN", { maximumFractionDigits: 1 }) : item.value}</strong>
                        <p>{item.label}</p>
                    </div>
                ))}
            </section>

            {report && reportData && (
                <section className="recycle-report-grid">
                    <div className="settings-card"><h2>Workflow</h2><p>Requested: {reportData.requested}</p><p>Pickup pending: {reportData.pickupPending}</p><p>Recycle pending: {reportData.recyclingPending}</p></div>
                    <div className="settings-card"><h2>Outcome</h2><p>Completed: {reportData.completed}</p><p>Rejected: {reportData.rejected}</p><p>Total weight: {reportData.totalWeightKg ?? 0} kg</p></div>
                </section>
            )}

            <section className="ops-table-wrap">
                <table className="ops-table">
                    <thead>
                    <tr>
                        <th>Recycle</th>
                        <th>User</th>
                        <th>Items</th>
                        <th>Weight</th>
                        <th>Status</th>
                        <th>Credits</th>
                        <th>Requested</th>
                        <th>Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    {loading && <tr><td colSpan={8}>Loading recycle requests...</td></tr>}
                    {!loading && rows.length === 0 && <tr><td colSpan={8}>No recycle records found.</td></tr>}
                    {!loading && rows.map((row) => (
                        <tr key={row.id}>
                            <td>
                                <div className="recycle-row-title">
                                    {imageUrl(row) ? <img src={imageUrl(row) ?? ""} alt="" /> : <span />}
                                    <div><strong>#{row.id}</strong><small>{row.title}</small></div>
                                </div>
                            </td>
                            <td>{row.recyclerName}<br /><small>{row.recyclerPhone ?? "-"}</small></td>
                            <td>{row.itemCount ?? "-"} item(s)</td>
                            <td>{row.approximateWeightKg ?? "-"} kg</td>
                            <td><span className={`badge ${statusBadgeClass(row.status)}`}>{statusLabels[row.status]}</span></td>
                            <td>{row.creditsAwarded ?? 0} tokens</td>
                            <td>{formatDate(row.requestedAt)}</td>
                            <td>
                                <div className="table-actions recycle-actions">
                                    {statusActions(row.status).map((item) => (
                                        <button key={item.action} className={`link-action ${item.tone === "danger" ? "danger" : ""}`} disabled={saving === row.id} onClick={() => void runAction(row, item.action)}>
                                            {item.label}
                                        </button>
                                    ))}
                                    <button className="link-action" onClick={() => setViewTarget(row)}>View</button>
                                    <button className="link-action warn" onClick={() => openEdit(row)}>Edit</button>
                                </div>
                            </td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            </section>

            <style jsx>{`
                .recycle-modal { max-width: 920px; }
                .recycle-media { height: 220px; border: 1px solid #e7edf7; border-radius: 12px; overflow: hidden; background: #f8fbff; margin-bottom: 14px; display: flex; align-items: center; justify-content: center; color: #617089; }
                .recycle-media img { width: 100%; height: 100%; object-fit: cover; }
                .recycle-edit-grid { display: grid; grid-template-columns: repeat(2, minmax(220px, 1fr)); gap: 12px; }
                .recycle-edit-grid label { display: flex; flex-direction: column; gap: 6px; font-size: 12px; font-weight: 800; color: #617089; }
                .recycle-edit-grid input, .recycle-edit-grid textarea { border: 1px solid #d5ddeb; border-radius: 8px; padding: 10px; font-size: 14px; color: #2b3648; }
                .recycle-edit-grid textarea { min-height: 86px; resize: vertical; }
                .recycle-edit-grid .wide { grid-column: 1 / -1; }
                .recycle-report-grid { display: grid; grid-template-columns: repeat(2, minmax(220px, 1fr)); gap: 12px; margin-bottom: 14px; }
                .recycle-report-grid p { color: #51627c; margin-top: 8px; }
                .recycle-row-title { display: flex; align-items: center; gap: 10px; }
                .recycle-row-title img, .recycle-row-title span { width: 42px; height: 50px; border-radius: 8px; object-fit: cover; background: #edf2f8; border: 1px solid #d5ddeb; }
                .recycle-row-title strong { display: block; }
                .recycle-row-title small, td small { color: #617089; }
                .modal-overlay { position: fixed; inset: 0; background: rgba(15, 23, 42, 0.42); display: flex; align-items: center; justify-content: center; z-index: 50; padding: 20px; }
                .modal { background: #fff; border-radius: 14px; width: min(100%, 920px); max-height: 92vh; overflow: auto; border: 1px solid #d5ddeb; box-shadow: 0 24px 70px rgba(15, 23, 42, 0.22); }
                .modal-header, .modal-footer { display: flex; align-items: center; justify-content: space-between; gap: 12px; padding: 16px; border-bottom: 1px solid #e7edf7; }
                .modal-footer { border-top: 1px solid #e7edf7; border-bottom: 0; justify-content: flex-end; }
                .modal-body { padding: 16px; }
                .detail-grid { display: grid; grid-template-columns: repeat(2, minmax(180px, 1fr)); gap: 12px; }
                .detail-grid label { font-size: 12px; font-weight: 800; color: #617089; }
                .detail-grid p { margin-top: 4px; color: #2b3648; }
                .btn { border: 1px solid #d5ddeb; border-radius: 8px; padding: 10px 14px; font-weight: 800; cursor: pointer; }
                .btn-primary { background: #12b981; border-color: #12b981; color: #fff; }
                .btn-secondary { background: #eff6ff; border-color: #c7dcff; color: #1459a6; }
                .btn-danger { background: #fff1f2; border-color: #fecdd3; color: #b42318; }
                .btn-cancel { background: #fff; color: #445266; }
                .close-btn { border: 0; background: transparent; font-size: 22px; cursor: pointer; color: #617089; }
                .recycle-actions { flex-wrap: wrap; gap: 8px; }
                .link-action.danger { color: #b42318; }
                @media (max-width: 760px) {
                    .recycle-edit-grid, .detail-grid, .recycle-report-grid { grid-template-columns: 1fr; }
                }
            `}</style>
        </>
    );
}
