"use client";

import { useCallback, useEffect, useMemo, useState } from "react";
import { API_BASE, apiJson } from "@/src/lib/api";
import type { AdminDonation, AdminDonationReport, DonationStatus } from "@/src/lib/types";

const API_ORIGIN = API_BASE.replace(/\/api\/?$/, "");

const statusLabels: Record<DonationStatus, string> = {
    REQUESTED: "Requested",
    PICKUP_PENDING: "Pickup pending",
    DONATION_PENDING: "Donation pending",
    COMPLETED: "Completed",
    REJECTED: "Rejected",
};

const statusBadgeClass = (status: DonationStatus) => {
    if (status === "COMPLETED") return "success";
    if (status === "REJECTED") return "danger";
    if (status === "REQUESTED") return "neutral";
    return "warning";
};

const formatDate = (value?: string | null) => {
    if (!value) return "-";
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) return value;
    return date.toLocaleDateString("en-IN", { day: "2-digit", month: "short", year: "numeric" });
};

const onlyDigits = (value: string, maxLength?: number) => {
    const digits = value.replace(/\D/g, "");
    return maxLength ? digits.slice(0, maxLength) : digits;
};

type DonationAdminPageProps = {
    title: string;
    description: string;
    status?: DonationStatus;
    report?: boolean;
};

type DonationAction = "APPROVE" | "REJECT" | "MARK_PICKED_UP" | "MARK_DONATED";

type EditDraft = {
    reward: string;
    adminNotes: string;
    contactName: string;
    contactPhone: string;
    pickupAddress: string;
    pickupCity: string;
    pickupArea: string;
    pickupLandmark: string;
    preferredPickupDate: string;
    preferredPickupWindow: string;
};

const toDraft = (donation: AdminDonation): EditDraft => ({
    reward: String(donation.reward ?? 0),
    adminNotes: donation.adminNotes ?? "",
    contactName: donation.contactName ?? "",
    contactPhone: donation.contactPhone ?? "",
    pickupAddress: donation.pickupAddress ?? "",
    pickupCity: donation.pickupCity ?? "",
    pickupArea: donation.pickupArea ?? "",
    pickupLandmark: donation.pickupLandmark ?? "",
    preferredPickupDate: donation.preferredPickupDate ?? "",
    preferredPickupWindow: donation.preferredPickupWindow ?? "",
});

const statusActions = (status: DonationStatus): Array<{ action: DonationAction; label: string; tone?: "danger" }> => {
    switch (status) {
        case "REQUESTED":
            return [
                { action: "APPROVE", label: "Approve" },
                { action: "REJECT", label: "Reject", tone: "danger" },
            ];
        case "PICKUP_PENDING":
            return [{ action: "MARK_PICKED_UP", label: "Mark Picked Up" }];
        case "DONATION_PENDING":
            return [{ action: "MARK_DONATED", label: "Mark Donated" }];
        default:
            return [];
    }
};

export default function DonationAdminPage({ title, description, status, report = false }: DonationAdminPageProps) {
    const [rows, setRows] = useState<AdminDonation[]>([]);
    const [reportData, setReportData] = useState<AdminDonationReport | null>(null);
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState<number | null>(null);
    const [error, setError] = useState<string | null>(null);
    const [viewTarget, setViewTarget] = useState<AdminDonation | null>(null);
    const [editTarget, setEditTarget] = useState<AdminDonation | null>(null);
    const [draft, setDraft] = useState<EditDraft | null>(null);

    const loadData = useCallback(async () => {
        setLoading(true);
        setError(null);
        try {
            if (report) {
                const payload = await apiJson<AdminDonationReport>("/admin/donations/report");
                setReportData(payload);
                setRows(payload.recentDonations ?? []);
            } else {
                const query = status ? `?status=${status}` : "";
                const payload = await apiJson<AdminDonation[]>(`/admin/donations${query}`);
                setRows(payload);
            }
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to load donations");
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
                { label: "Donation Pending", value: reportData.donationPending },
                { label: "Estimated Rewards", value: reportData.estimatedRewards },
            ];
        }
        return [
            { label: "Visible Requests", value: rows.length },
            { label: "Total Items", value: rows.reduce((sum, row) => sum + (row.itemCount ?? 0), 0) },
            { label: "Need Washing", value: rows.filter((row) => row.needsWashing).length },
            { label: "Rewards", value: rows.reduce((sum, row) => sum + (row.reward ?? 0), 0) },
        ];
    }, [reportData, rows]);

    const openEdit = (row: AdminDonation) => {
        setEditTarget(row);
        setDraft(toDraft(row));
        setError(null);
    };

    const closeEdit = () => {
        if (saving !== null) return;
        setEditTarget(null);
        setDraft(null);
    };

    const runAction = async (row: AdminDonation, action: DonationAction) => {
        setSaving(row.id);
        setError(null);
        try {
            const updated = await apiJson<AdminDonation>(`/admin/donations/${row.id}/actions`, {
                method: "POST",
                body: JSON.stringify({ action }),
            });
            setViewTarget((current) => (current?.id === updated.id ? updated : current));
            setEditTarget((current) => (current?.id === updated.id ? updated : current));
            await loadData();
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to update donation status");
        } finally {
            setSaving(null);
        }
    };

    const saveEdit = async () => {
        if (!editTarget || !draft) return;
        setSaving(editTarget.id);
        setError(null);
        try {
            if (draft.contactPhone && !/^(98|97|96)\d{8}$/.test(draft.contactPhone)) {
                throw new Error("Enter a valid 10-digit contact phone number.");
            }

            const updated = await apiJson<AdminDonation>(`/admin/donations/${editTarget.id}`, {
                method: "PATCH",
                body: JSON.stringify({
                    ...draft,
                    reward: Number(draft.reward || 0),
                }),
            });
            setRows((current) => current.map((row) => (row.id === updated.id ? updated : row)));
            setViewTarget((current) => (current?.id === updated.id ? updated : current));
            closeEdit();
            if (report) {
                await loadData();
            }
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to update donation");
        } finally {
            setSaving(null);
        }
    };

    const imageUrl = (row: AdminDonation) =>
        row.collectionImage ? `${API_ORIGIN}/images/uploads/${row.collectionImage}` : null;

    return (
        <>
            {viewTarget && (
                <div className="modal-overlay">
                    <div className="modal donation-modal">
                        <div className="modal-header">
                            <div>
                                <p className="eyebrow">Donation details</p>
                                <h2>Donation #{viewTarget.id}</h2>
                            </div>
                            <button className="close-btn" onClick={() => setViewTarget(null)}>×</button>
                        </div>
                        <div className="modal-body">
                            <div className="donation-media">
                                {imageUrl(viewTarget) ? <img src={imageUrl(viewTarget) ?? ""} alt="Donation collection" /> : <div>No image</div>}
                            </div>
                            <div className="detail-grid">
                                <div><label>Donor</label><p>{viewTarget.donorName}</p></div>
                                <div><label>Contact</label><p>{viewTarget.contactName ?? "-"} / {viewTarget.contactPhone ?? "-"}</p></div>
                                <div><label>Items</label><p>{viewTarget.itemCount}</p></div>
                                <div><label>Status</label><p>{statusLabels[viewTarget.status]}</p></div>
                                <div><label>Needs Washing</label><p>{viewTarget.needsWashing ? "Yes" : "No"}</p></div>
                                <div><label>Shoes / Accessories</label><p>{viewTarget.hasShoesOrAccessories ? "Yes" : "No"}</p></div>
                                <div><label>Pickup Date</label><p>{formatDate(viewTarget.preferredPickupDate)}</p></div>
                                <div><label>Pickup Time</label><p>{viewTarget.preferredPickupWindow ?? "-"}</p></div>
                                <div style={{ gridColumn: "1 / -1" }}><label>Pickup Address</label><p>{[viewTarget.pickupAddress, viewTarget.pickupArea, viewTarget.pickupCity].filter(Boolean).join(", ") || "-"}</p></div>
                                <div style={{ gridColumn: "1 / -1" }}><label>Item Description</label><p>{viewTarget.itemDescription}</p></div>
                                <div style={{ gridColumn: "1 / -1" }}><label>User Notes</label><p>{viewTarget.donationNotes ?? "-"}</p></div>
                                <div style={{ gridColumn: "1 / -1" }}><label>Admin Notes</label><p>{viewTarget.adminNotes ?? "-"}</p></div>
                            </div>
                        </div>
                        <div className="modal-footer">
                            {statusActions(viewTarget.status).map((item) => (
                                <button
                                    key={item.action}
                                    className={`btn ${item.tone === "danger" ? "btn-danger" : "btn-secondary"}`}
                                    type="button"
                                    disabled={saving === viewTarget.id}
                                    onClick={() => void runAction(viewTarget, item.action)}
                                >
                                    {item.label}
                                </button>
                            ))}
                            <button className="btn btn-primary" type="button" onClick={() => openEdit(viewTarget)}>Edit</button>
                            <button className="btn btn-cancel" type="button" onClick={() => setViewTarget(null)}>Close</button>
                        </div>
                    </div>
                </div>
            )}

            {editTarget && draft && (
                <div className="modal-overlay">
                    <div className="modal donation-modal">
                        <div className="modal-header">
                            <div>
                                <p className="eyebrow">Edit donation</p>
                                <h2>Donation #{editTarget.id}</h2>
                            </div>
                            <button className="close-btn" onClick={closeEdit}>×</button>
                        </div>
                        <div className="modal-body">
                            <div className="donation-edit-grid">
                                <label>Status<input value={statusLabels[editTarget.status]} readOnly /></label>
                                <label>Reward<input type="text" inputMode="numeric" pattern="[0-9]*" value={draft.reward} onChange={(event) => setDraft({ ...draft, reward: onlyDigits(event.target.value) })} /></label>
                                <label>Contact Name<input maxLength={120} value={draft.contactName} onChange={(event) => setDraft({ ...draft, contactName: event.target.value })} /></label>
                                <label>Contact Phone<input type="tel" inputMode="numeric" maxLength={10} pattern="^(98|97|96)[0-9]{8}$" title="Enter a valid 10-digit phone number" value={draft.contactPhone} onChange={(event) => setDraft({ ...draft, contactPhone: onlyDigits(event.target.value, 10) })} /></label>
                                <label>Pickup City<input maxLength={80} value={draft.pickupCity} onChange={(event) => setDraft({ ...draft, pickupCity: event.target.value })} /></label>
                                <label>Pickup Area<input maxLength={80} value={draft.pickupArea} onChange={(event) => setDraft({ ...draft, pickupArea: event.target.value })} /></label>
                                <label>Pickup Date<input type="date" value={draft.preferredPickupDate} onChange={(event) => setDraft({ ...draft, preferredPickupDate: event.target.value })} /></label>
                                <label>Pickup Time<input maxLength={80} value={draft.preferredPickupWindow} onChange={(event) => setDraft({ ...draft, preferredPickupWindow: event.target.value })} /></label>
                                <label className="wide">Pickup Address<textarea maxLength={500} value={draft.pickupAddress} onChange={(event) => setDraft({ ...draft, pickupAddress: event.target.value })} /></label>
                                <label className="wide">Landmark<input maxLength={160} value={draft.pickupLandmark} onChange={(event) => setDraft({ ...draft, pickupLandmark: event.target.value })} /></label>
                                <label className="wide">Admin Notes<textarea maxLength={1000} value={draft.adminNotes} onChange={(event) => setDraft({ ...draft, adminNotes: event.target.value })} /></label>
                            </div>
                        </div>
                        <div className="modal-footer">
                            <button className="btn btn-cancel" type="button" onClick={closeEdit}>Cancel</button>
                            <button className="btn btn-primary" type="button" disabled={saving === editTarget.id} onClick={saveEdit}>
                                {saving === editTarget.id ? "Saving..." : "Save Changes"}
                            </button>
                        </div>
                    </div>
                </div>
            )}

            <div className="panel-head">
                <div>
                    <p className="eyebrow">Donation</p>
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
                        <strong>{item.value.toLocaleString("en-IN")}</strong>
                        <p>{item.label}</p>
                    </div>
                ))}
            </section>

            {report && reportData && (
                <section className="donation-report-grid">
                    <div className="settings-card"><h2>Workflow</h2><p>Requested: {reportData.requested}</p><p>Pickup pending: {reportData.pickupPending}</p><p>Donation pending: {reportData.donationPending}</p></div>
                    <div className="settings-card"><h2>Outcome</h2><p>Completed: {reportData.completed}</p><p>Rejected: {reportData.rejected}</p><p>Need washing: {reportData.washingNeeded}</p></div>
                </section>
            )}

            <section className="ops-table-wrap">
                <table className="ops-table">
                    <thead>
                    <tr>
                        <th>Donation</th>
                        <th>Donor</th>
                        <th>Items</th>
                        <th>Pickup</th>
                        <th>Status</th>
                        <th>Reward</th>
                        <th>Requested</th>
                        <th>Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    {loading && <tr><td colSpan={8}>Loading donations...</td></tr>}
                    {!loading && rows.length === 0 && <tr><td colSpan={8}>No donation records found.</td></tr>}
                    {!loading && rows.map((row) => (
                        <tr key={row.id}>
                            <td>
                                <div className="donation-row-title">
                                    {imageUrl(row) ? <img src={imageUrl(row) ?? ""} alt="" /> : <span />}
                                    <div><strong>#{row.id}</strong><small>{row.needsWashing ? "Needs washing" : "Ready to sort"}</small></div>
                                </div>
                            </td>
                            <td>{row.donorName}<br /><small>{row.donorPhone ?? row.contactPhone ?? "-"}</small></td>
                            <td>{row.itemCount} item(s)</td>
                            <td>{row.pickupArea ?? "-"}, {row.pickupCity ?? "-"}<br /><small>{formatDate(row.preferredPickupDate)}</small></td>
                            <td><span className={`badge ${statusBadgeClass(row.status)}`}>{statusLabels[row.status]}</span></td>
                            <td>{row.reward ?? 0} tokens</td>
                            <td>{formatDate(row.requestedAt)}</td>
                            <td>
                                <div className="table-actions donation-actions">
                                    {statusActions(row.status).map((item) => (
                                        <button
                                            key={item.action}
                                            className={`link-action ${item.tone === "danger" ? "danger" : ""}`}
                                            disabled={saving === row.id}
                                            onClick={() => void runAction(row, item.action)}
                                        >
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
                .donation-modal { max-width: 920px; }
                .donation-media { height: 220px; border: 1px solid #e7edf7; border-radius: 12px; overflow: hidden; background: #f8fbff; margin-bottom: 14px; display: flex; align-items: center; justify-content: center; color: #617089; }
                .donation-media img { width: 100%; height: 100%; object-fit: cover; }
                .donation-edit-grid { display: grid; grid-template-columns: repeat(2, minmax(220px, 1fr)); gap: 12px; }
                .donation-edit-grid label { display: flex; flex-direction: column; gap: 6px; font-size: 12px; font-weight: 800; color: #617089; }
                .donation-edit-grid input, .donation-edit-grid select, .donation-edit-grid textarea { border: 1px solid #d5ddeb; border-radius: 8px; padding: 10px; font-size: 14px; color: #2b3648; }
                .donation-edit-grid textarea { min-height: 86px; resize: vertical; }
                .donation-edit-grid .wide { grid-column: 1 / -1; }
                .donation-report-grid { display: grid; grid-template-columns: repeat(2, minmax(220px, 1fr)); gap: 12px; margin-bottom: 14px; }
                .donation-report-grid p { color: #51627c; margin-top: 8px; }
                .donation-row-title { display: flex; align-items: center; gap: 10px; }
                .donation-row-title img, .donation-row-title span { width: 42px; height: 50px; border-radius: 8px; object-fit: cover; background: #edf2f8; border: 1px solid #d5ddeb; }
                .donation-row-title strong { display: block; }
                .donation-row-title small, td small { color: #617089; }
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
                .close-btn { border: 0; background: transparent; font-size: 26px; cursor: pointer; color: #617089; }
                .donation-actions { flex-wrap: wrap; gap: 8px; }
                .link-action.danger { color: #b42318; }
                @media (max-width: 760px) {
                    .donation-edit-grid, .detail-grid, .donation-report-grid { grid-template-columns: 1fr; }
                }
            `}</style>
        </>
    );
}
