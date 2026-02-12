"use client";

import { useCallback, useEffect, useMemo, useState } from "react";
import { DataGrid, GridColDef } from "@mui/x-data-grid";
import { Button, Chip, Stack } from "@mui/material";
import { apiFetch } from "@/src/lib/api";
import type { AdminOrder, OrderAction } from "@/src/lib/types";

const statusMap: Record<string, "success" | "warning" | "error" | "default"> = {
    SUCCESS: "success",
    PAID: "success",
    PENDING: "warning",
    FAILED: "error",
    REQUESTED: "warning",
};

const orderMap: Record<string, "success" | "warning" | "error" | "default"> = {
    SOLD: "success",
    VERIFIED: "warning",
    PENDING_VERIFICATION: "warning",
    REMOVED: "error",
};

const formatMoney = (value?: number) =>
    value === null || value === undefined ? "-" : `Rs. ${value.toLocaleString()}`;

export default function OrdersPage() {
    const [rows, setRows] = useState<AdminOrder[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [actionTarget, setActionTarget] = useState<number | null>(null);

    const loadOrders = useCallback(async () => {
        setLoading(true);
        setError(null);
        try {
            const res = await apiFetch("/admin/orders");
            const payload: AdminOrder[] = await res.json();
            setRows(payload);
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to load orders");
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => {
        void loadOrders();
    }, [loadOrders]);

    const triggerAction = useCallback(async (id: number, action: OrderAction) => {
        setActionTarget(id);
        setError(null);
        try {
            await apiFetch(`/admin/orders/${id}`, {
                method: "PATCH",
                body: JSON.stringify({ action }),
            });
            await loadOrders();
        } catch (err) {
            setError(err instanceof Error ? err.message : "Unable to update order");
        } finally {
            setActionTarget(null);
        }
    }, [loadOrders]);

    const columns = useMemo<GridColDef[]>(() => [
        { field: "id", headerName: "Order ID", width: 110 },
        { field: "buyer", headerName: "Buyer", minWidth: 160, flex: 1 },
        { field: "seller", headerName: "Seller", minWidth: 160, flex: 1 },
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
            field: "totalAmount",
            headerName: "Amount",
            width: 140,
            valueFormatter: (params) => formatMoney(params.value as number),
        },
        {
            field: "paymentMethod",
            headerName: "Payment",
            width: 130,
            renderCell: (params) => <Chip label={params.value} size="small" />,
        },
        {
            field: "paymentStatus",
            headerName: "Payment Status",
            width: 180,
            renderCell: (params) => (
                <Chip
                    label={params.value}
                    color={statusMap[params.value] ?? "default"}
                    size="small"
                />
            ),
        },
        {
            field: "orderStatus",
            headerName: "Order Status",
            width: 170,
            renderCell: (params) => (
                <Chip
                    label={params.value}
                    color={orderMap[params.value] ?? "default"}
                    size="small"
                />
            ),
        },
        {
            field: "orderedAt",
            headerName: "Ordered At",
            width: 200,
            valueFormatter: (params) => params.value ? new Date(params.value as string).toLocaleString() : "",
        },
        {
            field: "actions",
            headerName: "Actions",
            width: 320,
            sortable: false,
            filterable: false,
            renderCell: (params) => {
                const id = Number(params.row.id);
                const busy = id === actionTarget;
                const canComplete = params.row.orderStatus !== "SOLD";
                const canRefund = ["SUCCESS", "PAID"].includes(params.row.paymentStatus);
                return (
                    <Stack direction="row" spacing={1}>
                        <Button
                            size="small"
                            variant="outlined"
                            onClick={() => alert(`Viewing order ${id}`)}
                        >
                            View
                        </Button>
                        {canComplete && (
                            <Button
                                size="small"
                                color="success"
                                disabled={busy}
                                onClick={() => void triggerAction(id, "COMPLETE")}
                            >
                                Complete
                            </Button>
                        )}
                        {canRefund && (
                            <Button
                                size="small"
                                color="error"
                                disabled={busy}
                                onClick={() => void triggerAction(id, "REFUND")}
                            >
                                Refund
                            </Button>
                        )}
                    </Stack>
                );
            },
        },
    ], [actionTarget, triggerAction]);

    return (
        <div style={{ height: 620, width: "100%" }}>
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
