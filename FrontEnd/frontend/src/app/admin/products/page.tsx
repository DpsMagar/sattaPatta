"use client";

import { useCallback, useEffect, useMemo, useState } from "react";
import { DataGrid, GridColDef } from "@mui/x-data-grid";
import { Button, Chip, Stack } from "@mui/material";
import { apiFetch } from "@/src/lib/api";
import type { AdminProduct, ProductAction } from "@/src/lib/types";

const statusPalette: Record<string, "warning" | "success" | "error" | "default"> = {
    PENDING_VERIFICATION: "warning",
    VERIFIED: "success",
    SOLD: "success",
    REMOVED: "error",
};

const humanize = (value: string) => value.replace(/_/g, " ").toLowerCase().replace(/^\w/, (c) => c.toUpperCase());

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

    const columns = useMemo<GridColDef[]>(() => [
        { field: "id", headerName: "ID", width: 90 },
        { field: "title", headerName: "Title", flex: 1, minWidth: 180 },
        {
            field: "category",
            headerName: "Category",
            width: 140,
            renderCell: (params) => <Chip label={params.value} size="small" />,
        },
        { field: "seller", headerName: "Seller", flex: 1, minWidth: 150 },
        {
            field: "listingType",
            headerName: "Type",
            width: 120,
            renderCell: (params) => (
                <Chip
                    label={params.value}
                    color={params.value === "SELL" ? "primary" : "success"}
                    size="small"
                />
            ),
        },
        {
            field: "price",
            headerName: "Price",
            width: 120,
            type: "number",
            valueFormatter: (params) =>
                params.value === null || params.value === undefined ? "-" : `Rs. ${params.value}`,
        },
        {
            field: "status",
            headerName: "Status",
            width: 170,
            renderCell: (params) => (
                <Chip
                    label={humanize(params.value)}
                    color={statusPalette[params.value] ?? "default"}
                    size="small"
                />
            ),
        },
        {
            field: "createdAt",
            headerName: "Created At",
            width: 180,
            valueFormatter: (params) => params.value ? new Date(params.value as string).toLocaleString() : "",
        },
        {
            field: "actions",
            headerName: "Actions",
            width: 280,
            sortable: false,
            filterable: false,
            align: "center",
            headerAlign: "center",
            renderCell: (params) => {
                const id = Number(params.row.id);
                const isPending = params.row.status === "PENDING_VERIFICATION";
                const busy = actionTarget === id;
                return (
                    <Stack direction="row" spacing={1} justifyContent="center">
                        <Button
                            size="small"
                            variant="outlined"
                            onClick={() => alert(`Viewing details for #${id}`)}
                        >
                            View
                        </Button>
                        {isPending && (
                            <>
                                <Button
                                    size="small"
                                    color="success"
                                    disabled={busy}
                                    onClick={() => void handleAction(id, "APPROVE")}
                                >
                                    Approve
                                </Button>
                                <Button
                                    size="small"
                                    color="error"
                                    disabled={busy}
                                    onClick={() => void handleAction(id, "REJECT")}
                                >
                                    Reject
                                </Button>
                            </>
                        )}
                    </Stack>
                );
            },
        },
    ], [actionTarget, handleAction]);

    return (
        <div style={{ height: 600, width: "100%" }}>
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
