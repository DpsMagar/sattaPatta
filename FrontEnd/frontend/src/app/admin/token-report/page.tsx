"use client";

import { useCallback, useEffect, useMemo, useState } from "react";
import { apiJson } from "@/src/lib/api";
import type { AdminTokenReport } from "@/src/lib/types";

const formatMoney = (value?: number) =>
    value === null || value === undefined ? "-" : `Rs. ${value.toLocaleString("en-IN")}`;

const paymentBadgeClass = (status: string) => {
    if (status === "SUCCESS" || status === "PAID") return "success";
    if (status === "PENDING" || status === "REQUESTED") return "warning";
    if (status === "FAILED") return "danger";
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

type TokenFilters = {
    paymentStatus: string;
    paymentMethod: string;
    buyer: string;
    orderedDate: string;
};

const initialFilters: TokenFilters = {
    paymentStatus: "",
    paymentMethod: "",
    buyer: "",
    orderedDate: "",
};

const FILTER_DEBOUNCE_MS = 300;

export default function TokenReportPage() {
    const [rows, setRows] = useState<AdminTokenReport[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [draftFilters, setDraftFilters] = useState<TokenFilters>(initialFilters);
    const [appliedFilters, setAppliedFilters] = useState<TokenFilters>(initialFilters);

    const loadReports = useCallback(async () => {
        setLoading(true);
        setError(null);
        try {
            const payload = await apiJson<AdminTokenReport[]>("/admin/token-reports");
            setRows(payload);
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to load token report");
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => {
        void loadReports();
    }, [loadReports]);

    useEffect(() => {
        const timeout = setTimeout(() => {
            setAppliedFilters(draftFilters);
        }, FILTER_DEBOUNCE_MS);
        return () => clearTimeout(timeout);
    }, [draftFilters]);

    const filteredRows = useMemo(() => {
        return rows.filter((row) => {
            if (appliedFilters.paymentStatus && row.paymentStatus !== appliedFilters.paymentStatus) return false;
            if (appliedFilters.paymentMethod && !includesIgnoreCase(row.paymentMethod, appliedFilters.paymentMethod)) return false;
            if (appliedFilters.buyer && !includesIgnoreCase(row.buyer, appliedFilters.buyer)) return false;
            return !appliedFilters.orderedDate || toLocalDate(row.orderedAt) === appliedFilters.orderedDate;
        });
    }, [rows, appliedFilters]);

    return (
        <>
            <div className="panel-head">
                <div>
                    <h1>Token Report</h1>
                    <p className="panel-sub">Token purchase transactions tracked separately from marketplace item orders.</p>
                </div>
                <div className="panel-tools">
                    <button className="ops-btn-line" onClick={() => void loadReports()}>Refresh</button>
                </div>
            </div>

            {error && <div className="notice-error">{error}</div>}

            <section className="filter-strip">
                <div className="filter-grid token-report-filter-grid">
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
                            value={draftFilters.orderedDate}
                            onChange={(e) => setDraftFilters((prev) => ({ ...prev, orderedDate: e.target.value }))}
                        />
                    </div>
                    <div className="filter-cell token-report-clear-cell">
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

            <style>{`
        .token-report-filter-grid {
          grid-template-columns: repeat(5, minmax(140px, 1fr));
        }
        .token-report-clear-cell button {
          width: 100%;
        }
        @media (max-width: 1180px) {
          .token-report-filter-grid {
            grid-template-columns: repeat(3, minmax(140px, 1fr));
          }
        }
        @media (max-width: 820px) {
          .token-report-filter-grid {
            grid-template-columns: repeat(2, minmax(140px, 1fr));
          }
        }
        @media (max-width: 560px) {
          .token-report-filter-grid {
            grid-template-columns: 1fr;
          }
        }
      `}</style>

            <section className="ops-table-wrap">
                <table className="ops-table">
                    <thead>
                    <tr>
                        <th>ID</th>
                        <th>Buyer</th>
                        <th>Tokens</th>
                        <th>Amount</th>
                        <th>Payment Method</th>
                        <th>Payment Status</th>
                        <th>Ordered At</th>
                    </tr>
                    </thead>
                    <tbody>
                    {(loading ? new Array(10).fill(null) : filteredRows).map((row, idx) => (
                        <tr key={row?.id ?? `loading-${idx}`}>
                            <td>{row?.id ?? "..."}</td>
                            <td>{row?.buyer ?? "..."}</td>
                            <td>{row ? row.tokenCount.toLocaleString("en-IN") : "..."}</td>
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
                        </tr>
                    ))}
                    </tbody>
                </table>
            </section>
        </>
    );
}
