"use client";

import { useCallback, useEffect, useState } from "react";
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

export default function UsersPage() {
    const [rows, setRows] = useState<AdminUser[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [actionTarget, setActionTarget] = useState<number | null>(null);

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

    return (
        <>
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
                        <select defaultValue="">
                            <option value="">All roles</option>
                            <option value="USER">User</option>
                            <option value="SELLER">Seller</option>
                            <option value="ADMIN">Admin</option>
                            <option value="SUPER_ADMIN">Super Admin</option>
                        </select>
                    </div>
                    <div className="filter-cell">
                        <label>Status</label>
                        <select defaultValue="">
                            <option value="">All status</option>
                            <option value="ACTIVE">Active</option>
                            <option value="SUSPENDED">Suspended</option>
                            <option value="BANNED">Banned</option>
                        </select>
                    </div>
                    <div className="filter-cell">
                        <label>Name</label>
                        <input type="text" placeholder="Search user" />
                    </div>
                    <div className="filter-cell">
                        <label>Email</label>
                        <input type="text" placeholder="Search email" />
                    </div>
                    <div className="filter-cell">
                        <label>Registered Date</label>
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
                    {(loading ? new Array(10).fill(null) : rows).map((row, idx) => (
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
                                        <button className="link-action" type="button" onClick={() => alert(`Viewing ${row.name}`)}>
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
        </>
    );
}
