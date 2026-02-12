"use client";

import { useCallback, useEffect, useMemo, useState } from "react";
import { DataGrid, GridColDef } from "@mui/x-data-grid";
import { Button, Chip, Stack } from "@mui/material";
import { apiFetch } from "@/src/lib/api";
import type { AdminUser, UserStatusAction } from "@/src/lib/types";

const statusPalette: Record<string, "success" | "warning" | "error" | "default"> = {
    ACTIVE: "success",
    SUSPENDED: "warning",
    BANNED: "error",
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

    const columns = useMemo<GridColDef[]>(() => [
        { field: "id", headerName: "ID", width: 80 },
        { field: "name", headerName: "Name", flex: 1, minWidth: 180 },
        { field: "email", headerName: "Email", flex: 1.2, minWidth: 220 },
        {
            field: "role",
            headerName: "Role",
            width: 140,
            renderCell: (params) => (
                <Chip
                    label={params.value}
                    color={params.value === "ADMIN" || params.value === "SUPER_ADMIN" ? "secondary" : "primary"}
                    size="small"
                />
            ),
        },
        {
            field: "status",
            headerName: "Status",
            width: 150,
            renderCell: (params) => (
                <Chip
                    label={params.value}
                    color={statusPalette[params.value] ?? "default"}
                    size="small"
                />
            ),
        },
        {
            field: "tokens",
            headerName: "Tokens",
            width: 120,
            type: "number",
        },
        {
            field: "registeredAt",
            headerName: "Registered",
            width: 180,
            valueFormatter: (params) => params.value ? new Date(params.value as string).toLocaleDateString() : "",
        },
        {
            field: "actions",
            headerName: "Actions",
            width: 320,
            sortable: false,
            filterable: false,
            renderCell: (params) => {
                const id = Number(params.row.id);
                const status = params.row.status;
                const busy = id === actionTarget;
                const actions: Array<{ label: string; action: UserStatusAction; color: "warning" | "error" | "success" }> = [];

                if (status === "ACTIVE") {
                    actions.push({ label: "Suspend", action: "SUSPEND", color: "warning" });
                    actions.push({ label: "Ban", action: "BAN", color: "error" });
                } else if (status === "SUSPENDED") {
                    actions.push({ label: "Activate", action: "ACTIVATE", color: "success" });
                    actions.push({ label: "Ban", action: "BAN", color: "error" });
                } else if (status === "BANNED") {
                    actions.push({ label: "Activate", action: "ACTIVATE", color: "success" });
                }

                return (
                    <Stack direction="row" spacing={1}>
                        <Button
                            size="small"
                            variant="outlined"
                            onClick={() => alert(`Viewing ${params.row.name}`)}
                        >
                            View
                        </Button>
                        {actions.map((item) => (
                            <Button
                                key={item.label}
                                size="small"
                                color={item.color}
                                disabled={busy}
                                onClick={() => void handleAction(id, item.action)}
                            >
                                {item.label}
                            </Button>
                        ))}
                    </Stack>
                );
            },
        },
    ], [actionTarget, handleAction]);

    return (
        <div style={{ height: 580, width: "100%" }}>
            {error && <p style={{ color: "#b91c1c", marginBottom: 12 }}>{error}</p>}
            <DataGrid
                rows={rows}
                columns={columns}
                loading={loading || actionTarget !== null}
                pageSizeOptions={[5, 10, 20]}
                initialState={{
                    pagination: { paginationModel: { pageSize: 10, page: 0 } },
                }}
                disableRowSelectionOnClick
            />
        </div>
    );
}
