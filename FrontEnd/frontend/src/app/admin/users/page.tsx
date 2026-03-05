"use client";

import { useCallback, useEffect, useMemo, useState } from "react";
import { apiFetch } from "@/src/lib/api";
import type { AdminUser, UserStatusAction } from "@/src/lib/types";

const statusBadgeClass = (status: string) => {
    if (status === "ACTIVE") return "success";
    if (status === "SUSPENDED") return "warning";
    if (status === "BANNED") return "danger";
    return "gray";
};

const roleBadgeClass = (role: string) => {
    if (role === "SUPER_ADMIN" || role === "ADMIN") return "neutral";
    if (role === "SELLER") return "warning";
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

type UserFilters = {
    role: string;
    status: string;
    name: string;
    email: string;
    registeredDate: string;
};

const initialFilters: UserFilters = {
    role: "",
    status: "",
    name: "",
    email: "",
    registeredDate: "",
};

const FILTER_DEBOUNCE_MS = 300;

export default function UsersPage() {
    const [rows, setRows] = useState<AdminUser[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [actionTarget, setActionTarget] = useState<number | null>(null);
    const [viewTarget, setViewTarget] = useState<AdminUser | null>(null);
    const [draftFilters, setDraftFilters] = useState<UserFilters>(initialFilters);
    const [appliedFilters, setAppliedFilters] = useState<UserFilters>(initialFilters);

    const loadUsers = useCallback(async () => {
        setLoading(true);
        setError(null);
        try {
            const res = await apiFetch("/admin/users");
            const payload: AdminUser[] = await res.json();
            setRows(payload);
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to load users");
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => {
        void loadUsers();
    }, [loadUsers]);

    useEffect(() => {
        const timeout = setTimeout(() => {
            setAppliedFilters(draftFilters);
        }, FILTER_DEBOUNCE_MS);
        return () => clearTimeout(timeout);
    }, [draftFilters]);

    const handleAction = useCallback(async (id: number, action: UserStatusAction) => {
        setActionTarget(id);
        setError(null);
        try {
            await apiFetch(`/admin/users/${id}`, {
                method: "PATCH",
                body: JSON.stringify({ action }),
            });
            await loadUsers();
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to update user");
        } finally {
            setActionTarget(null);
        }
    }, [loadUsers]);

    const filteredRows = useMemo(() => {
        return rows.filter((row) => {
            if (appliedFilters.role && row.role !== appliedFilters.role) return false;
            if (appliedFilters.status && row.status !== appliedFilters.status) return false;
            if (appliedFilters.name && !includesIgnoreCase(row.name, appliedFilters.name)) return false;
            if (appliedFilters.email && !includesIgnoreCase(row.email, appliedFilters.email)) return false;
            return !appliedFilters.registeredDate || toLocalDate(row.registeredAt) === appliedFilters.registeredDate;
        });
    }, [rows, appliedFilters]);

    return (
        <>
            {viewTarget && (
                <div className="modal-overlay">
                    <div className="modal">
                        <div className="modal-header">
                            <div>
                                <p className="eyebrow">User details</p>
                                <h2>User #{viewTarget.id}</h2>
                            </div>
                            <button className="close-btn" onClick={() => setViewTarget(null)}>
                                ×
                            </button>
                        </div>
                        <div className="modal-body">
                            <div className="detail-grid">
                                <div>
                                    <label>Name</label>
                                    <p>{viewTarget.name}</p>
                                </div>
                                <div>
                                    <label>Email</label>
                                    <p>{viewTarget.email}</p>
                                </div>
                                <div>
                                    <label>Role</label>
                                    <p>{viewTarget.role}</p>
                                </div>
                                <div>
                                    <label>Status</label>
                                    <p>{viewTarget.status}</p>
                                </div>
                                <div>
                                    <label>Tokens</label>
                                    <p>{viewTarget.tokens}</p>
                                </div>
                                <div>
                                    <label>Registered</label>
                                    <p>{new Date(viewTarget.registeredAt).toLocaleString("en-IN")}</p>
                                </div>
                            </div>
                        </div>
                        <div className="modal-footer">
                            {viewTarget.status === "ACTIVE" ? (
                                <>
                                    <button
                                        className="btn btn-warn"
                                        type="button"
                                        disabled={actionTarget === viewTarget.id}
                                        onClick={() => void handleAction(viewTarget.id, "SUSPEND")}
                                    >
                                        {actionTarget === viewTarget.id ? "Suspending..." : "Suspend"}
                                    </button>
                                    <button
                                        className="btn btn-danger"
                                        type="button"
                                        disabled={actionTarget === viewTarget.id}
                                        onClick={() => void handleAction(viewTarget.id, "BAN")}
                                    >
                                        {actionTarget === viewTarget.id ? "Banning..." : "Ban"}
                                    </button>
                                </>
                            ) : (
                                <button
                                    className="btn btn-primary"
                                    type="button"
                                    disabled={actionTarget === viewTarget.id}
                                    onClick={() => void handleAction(viewTarget.id, "ACTIVATE")}
                                >
                                    {actionTarget === viewTarget.id ? "Activating..." : "Activate"}
                                </button>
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
                    <h1>Users</h1>
                    <p className="panel-sub">Monitor account roles, tokens, and moderation status.</p>
                </div>
                <div className="panel-tools">
                    <button className="ops-btn-line" onClick={() => void loadUsers()}>Refresh</button>
                </div>
            </div>

            {error && <div className="notice-error">{error}</div>}

            <section className="filter-strip">
                <div className="filter-grid">
                    <div className="filter-cell">
                        <label>Role</label>
                        <select
                            value={draftFilters.role}
                            onChange={(e) => setDraftFilters((prev) => ({ ...prev, role: e.target.value }))}
                        >
                            <option value="">All roles</option>
                            <option value="USER">User</option>
                            <option value="SELLER">Seller</option>
                            <option value="ADMIN">Admin</option>
                            <option value="SUPER_ADMIN">Super Admin</option>
                        </select>
                    </div>
                    <div className="filter-cell">
                        <label>Status</label>
                        <select
                            value={draftFilters.status}
                            onChange={(e) => setDraftFilters((prev) => ({ ...prev, status: e.target.value }))}
                        >
                            <option value="">All status</option>
                            <option value="ACTIVE">Active</option>
                            <option value="SUSPENDED">Suspended</option>
                            <option value="BANNED">Banned</option>
                        </select>
                    </div>
                    <div className="filter-cell">
                        <label>Name</label>
                        <input
                            type="text"
                            placeholder="Search user"
                            value={draftFilters.name}
                            onChange={(e) => setDraftFilters((prev) => ({ ...prev, name: e.target.value }))}
                        />
                    </div>
                    <div className="filter-cell">
                        <label>Email</label>
                        <input
                            type="text"
                            placeholder="Search email"
                            value={draftFilters.email}
                            onChange={(e) => setDraftFilters((prev) => ({ ...prev, email: e.target.value }))}
                        />
                    </div>
                    <div className="filter-cell">
                        <label>Registered Date</label>
                        <input
                            type="date"
                            value={draftFilters.registeredDate}
                            onChange={(e) => setDraftFilters((prev) => ({ ...prev, registeredDate: e.target.value }))}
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
                        <th>Name</th>
                        <th>Email</th>
                        <th>Role</th>
                        <th>Status</th>
                        <th>Tokens</th>
                        <th>Registered</th>
                        <th>Action</th>
                    </tr>
                    </thead>
                    <tbody>
                    {(loading ? new Array(10).fill(null) : filteredRows).map((row, idx) => (
                        <tr key={row?.id ?? `loading-${idx}`}>
                            <td>{row?.id ?? "..."}</td>
                            <td>{row?.name ?? "..."}</td>
                            <td>{row?.email ?? "..."}</td>
                            <td>
                                {row ? (
                                    <span className={`badge ${roleBadgeClass(row.role)}`}>{row.role}</span>
                                ) : (
                                    <span className="badge gray">Loading</span>
                                )}
                            </td>
                            <td>
                                {row ? (
                                    <span className={`badge ${statusBadgeClass(row.status)}`}>{row.status}</span>
                                ) : (
                                    <span className="badge gray">Loading</span>
                                )}
                            </td>
                            <td>{row?.tokens ?? "..."}</td>
                            <td>
                                {row
                                    ? new Date(row.registeredAt).toLocaleDateString("en-IN", {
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
                                        {row.status === "ACTIVE" && (
                                            <>
                                                <button
                                                    className="link-action warn"
                                                    type="button"
                                                    disabled={row.id === actionTarget}
                                                    onClick={() => void handleAction(row.id, "SUSPEND")}
                                                >
                                                    Suspend
                                                </button>
                                                <button
                                                    className="link-action danger"
                                                    type="button"
                                                    disabled={row.id === actionTarget}
                                                    onClick={() => void handleAction(row.id, "BAN")}
                                                >
                                                    Ban
                                                </button>
                                            </>
                                        )}
                                        {row.status !== "ACTIVE" && (
                                            <button
                                                className="link-action"
                                                type="button"
                                                disabled={row.id === actionTarget}
                                                onClick={() => void handleAction(row.id, "ACTIVATE")}
                                            >
                                                Activate
                                            </button>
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
          width: min(520px, 94vw);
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
        .detail-grid {
          display: grid;
          grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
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
        .btn-warn {
          background: #f59e0b;
          color: #111827;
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
