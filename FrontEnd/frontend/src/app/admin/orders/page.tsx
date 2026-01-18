"use client";

import { DataGrid, GridColDef } from "@mui/x-data-grid";
import { Button, Chip, Stack } from "@mui/material";

const columns: GridColDef[] = [
    { field: "id", headerName: "Order ID", width: 100 },

    { field: "buyer", headerName: "Buyer", width:160},

    { field: "seller", headerName: "Seller", width:160 },

    {
        field: "listingType",
        headerName: "Type",
        width: 120,
        renderCell: (params) => (
            <Chip
                label={params.value}
                color={
                    params.value === "SELL"
                        ? "primary"
                        : params.value === "DONATE"
                            ? "success"
                            : "warning"
                }
                size="small"
            />
        ),
    },

    {
        field: "totalAmount",
        headerName: "Amount",
        width: 120,
        type: "number",
        valueFormatter: (value) =>
            value ? `Rs. ${value}` : "-",
    },

    {
        field: "paymentMethod",
        headerName: "Payment",
        width: 120,
        renderCell: (params) => (
            <Chip label={params.value} size="small" />
        ),
    },

    {
        field: "paymentStatus",
        headerName: "Payment Status",
        width: 160,
        renderCell: (params) => (
            <Chip
                label={params.value}
                color={
                    params.value === "PAID"
                        ? "success"
                        : params.value === "PENDING"
                            ? "warning"
                            : "error"
                }
                size="small"
            />
        ),
    },

    {
        field: "orderStatus",
        headerName: "Order Status",
        width: 160,
        renderCell: (params) => (
            <Chip
                label={params.value}
                color={
                    params.value === "COMPLETED"
                        ? "success"
                        : params.value === "CANCELLED"
                            ? "error"
                            : "warning"
                }
                size="small"
            />
        ),
    },

    {
        field: "orderedAt",
        headerName: "Ordered At",
        width: 170,
    },

    {
        field: "actions",
        headerName: "Actions",
        width: 260,
        sortable: false,
        filterable: false,
        renderCell: (params) => (
            <Stack direction="row" spacing={1}>
                <Button
                    size="small"
                    variant="outlined"
                    onClick={() =>
                        console.log("View order", params.row.id)
                    }
                >
                    View
                </Button>

                {params.row.orderStatus === "PENDING" && (
                    <Button
                        size="small"
                        color="success"
                        onClick={() =>
                            console.log("Mark completed", params.row.id)
                        }
                    >
                        Complete
                    </Button>
                )}

                {params.row.paymentStatus === "PAID" && (
                    <Button
                        size="small"
                        color="error"
                        onClick={() =>
                            console.log("Refund order", params.row.id)
                        }
                    >
                        Refund
                    </Button>
                )}
            </Stack>
        ),
    },
];

const rows = [
    {
        id: 5001,
        buyer: "Alice Johnson",
        seller: "Bob Smith",
        listingType: "SELL",
        totalAmount: 3500,
        paymentMethod: "Esewa",
        paymentStatus: "PAID",
        orderStatus: "COMPLETED",
        orderedAt: "2025-01-18 14:32",
    },
    {
        id: 5002,
        buyer: "Charlie",
        seller: "Store XYZ",
        listingType: "SELL",
        totalAmount: 2800,
        paymentMethod: "Khalti",
        paymentStatus: "PAID",
        orderStatus: "PENDING",
        orderedAt: "2025-01-19 10:05",
    },
    {
        id: 5003,
        buyer: "Daisy",
        seller: "Alice Johnson",
        listingType: "DONATE",
        totalAmount: null,
        paymentMethod: "-",
        paymentStatus: "N/A",
        orderStatus: "COMPLETED",
        orderedAt: "2025-01-17 08:50",
    },
];

export default function Page() {
    return (
        <div style={{ height: 560, width: "100%" }}>
            <DataGrid
                rows={rows}
                columns={columns}
                pageSizeOptions={[5, 10, 20]}
                initialState={{
                    pagination: {
                        paginationModel: { pageSize: 5, page: 0 },
                    },
                }}
                disableRowSelectionOnClick
            />
        </div>
    );
}
