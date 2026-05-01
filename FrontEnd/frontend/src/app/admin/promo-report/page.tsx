"use client";

import { useCallback, useEffect, useState } from "react";
import { apiJson } from "@/src/lib/api";
import type { AdminPromoReport } from "@/src/lib/types";

const formatDateTime = (value?: string | null) => {
    if (!value) return "No expiry";
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) return value;
    return date.toLocaleString("en-IN");
};

export default function PromoReportPage() {
    const [report, setReport] = useState<AdminPromoReport | null>(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    const loadReport = useCallback(async () => {
        setLoading(true);
        setError(null);
        try {
            const payload = await apiJson<AdminPromoReport>("/admin/promocodes/report");
            setReport(payload);
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to load promo report");
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => {
        void loadReport();
    }, [loadReport]);

    const cards = [
        { label: "Total Codes", value: report?.totalCodes ?? 0 },
        { label: "Active Codes", value: report?.activeCodes ?? 0 },
        { label: "Claims", value: report?.totalClaims ?? 0 },
        { label: "Issued Tokens", value: report?.totalIssuedTokens ?? 0 },
        { label: "Issued Free Listings", value: report?.totalIssuedFreeListings ?? 0 },
        { label: "Used Free Listings", value: report?.totalUsedFreeListings ?? 0 },
    ];

    return (
        <>
            <div className="panel-head">
                <div>
                    <h1>Promo Report</h1>
                    <p className="panel-sub">Track promo code issuance, free-listing usage, token-credit usage, and recent collections.</p>
                </div>
                <div className="panel-tools">
                    <button className="ops-btn-line" onClick={() => void loadReport()} disabled={loading}>
                        Refresh
                    </button>
                </div>
            </div>

            {error && <div className="notice-error">{error}</div>}

            <section className="summary-grid">
                {cards.map((card) => (
                    <article key={card.label} className="summary-card">
                        <strong>{loading ? "--" : Number(card.value).toLocaleString("en-IN")}</strong>
                        <p>{card.label}</p>
                    </article>
                ))}
            </section>

            <section className="ops-table-wrap">
                <table className="ops-table">
                    <thead>
                    <tr>
                        <th>Claim ID</th>
                        <th>Code</th>
                        <th>Type</th>
                        <th>User</th>
                        <th>Claimed</th>
                        <th>Remaining</th>
                        <th>Status</th>
                        <th>Expires</th>
                        <th>Collected</th>
                    </tr>
                    </thead>
                    <tbody>
                    {(loading ? new Array(8).fill(null) : report?.recentClaims ?? []).map((row, idx) => (
                        <tr key={row?.claimId ?? `promo-report-${idx}`}>
                            <td>{row?.claimId ?? "..."}</td>
                            <td>
                                <div>{row?.code ?? "..."}</div>
                                <small>{row?.title ?? ""}</small>
                            </td>
                            <td>{row ? row.promoType === "FREE_LISTING" ? "Free Listing" : "Token Credit" : "..."}</td>
                            <td>{row?.userName ?? "..."}</td>
                            <td>
                                {row
                                    ? row.promoType === "FREE_LISTING"
                                        ? `${row.claimedFreeListings.toLocaleString("en-IN")} free listing${row.claimedFreeListings === 1 ? "" : "s"}`
                                        : `${row.claimedTokens.toLocaleString("en-IN")} tokens`
                                    : "..."}
                            </td>
                            <td>
                                {row
                                    ? row.promoType === "FREE_LISTING"
                                        ? `${row.remainingFreeListings.toLocaleString("en-IN")} free listing${row.remainingFreeListings === 1 ? "" : "s"}`
                                        : `${row.remainingTokens.toLocaleString("en-IN")} tokens`
                                    : "..."}
                            </td>
                            <td>
                                {row ? (
                                    <span className={`badge ${row.status === "ACTIVE" ? "success" : row.status === "EXPIRED" ? "danger" : "gray"}`}>
                                        {row.status}
                                    </span>
                                ) : (
                                    <span className="badge gray">Loading</span>
                                )}
                            </td>
                            <td>{row ? formatDateTime(row.expiresAt) : "..."}</td>
                            <td>{row ? formatDateTime(row.claimedAt) : "..."}</td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            </section>
        </>
    );
}
