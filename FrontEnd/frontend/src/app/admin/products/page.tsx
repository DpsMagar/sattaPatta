"use client";

import { DataGrid, GridColDef } from "@mui/x-data-grid";
import { Button, Chip, Stack } from "@mui/material";

const columns: GridColDef[] = [
    { field: "id", headerName: "ID", width: 80 },

    { field: "title", headerName: "Title", flex: 1 },

    {
        field: "category",
        headerName: "Category",
        width: 130,
        renderCell: (params) => (
            <Chip label={params.value} size="small" />
        ),
    },

    { field: "seller", headerName: "Seller", flex: 1 },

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
        field: "price",
        headerName: "Price",
        width: 100,
        type: "number",
        valueFormatter: (value) =>
            value ? `Rs. ${value}` : "-",
    },

    {
        field: "status",
        headerName: "Status",
        width: 140,
        renderCell: (params) => (
            <Chip
                label={params.value}
                color={
                    params.value === "PENDING"
                        ? "warning"
                        : params.value === "APPROVED"
                            ? "success"
                            : params.value === "REJECTED"
                                ? "error"
                                : "default"
                }
                size="small"
            />
        ),
    },

    {
        field: "boosted",
        headerName: "Boosted",
        width: 100,
        renderCell: (params) =>
            params.value ? (
                <Chip label="Yes" color="secondary" size="small" />
            ) : (
                <Chip label="No" size="small" />
            ),
    },

    {
        field: "createdAt",
        headerName: "Created At",
        width: 160,
    },

    {
        field: "actions",
        headerName: "Actions",
        width: 260,
        sortable: false,
        filterable: false,
        align: "center",        // centers cell content
        headerAlign: "center",  // centers header text
        renderCell: (params) => (
            <Stack
                direction="row"
                spacing={1}
                justifyContent="center"
                alignItems="center"
                sx={{ width: "100%" }} // VERY important
            >
                <Button
                    size="small"
                    variant="outlined"
                    onClick={() => console.log("View product", params.row.id)}
                >
                    View
                </Button>

                {params.row.status === "PENDING" && (
                    <>
                        <Button
                            size="small"
                            color="success"
                            onClick={() => console.log("Approve", params.row.id)}
                        >
                            Approve
                        </Button>

                        <Button
                            size="small"
                            color="error"
                            onClick={() => console.log("Reject", params.row.id)}
                        >
                            Reject
                        </Button>
                    </>
                )}
            </Stack>
        ),
    }
];

const rows = [
    {
        id: 101,
        title: "Nike Air Max Shoes",
        category: "Shoes",
        seller: "Alice Johnson",
        listingType: "SELL",
        price: 3500,
        status: "PENDING",
        boosted: true,
        createdAt: "2025-01-15",
    },
    {
        id: 102,
        title: "Denim Jacket",
        category: "Clothes",
        seller: "Bob Smith",
        listingType: "DONATE",
        price: null,
        status: "APPROVED",
        boosted: false,
        createdAt: "2025-01-10",
    },
    {
        id: 103,
        title: "Running Sneakers",
        category: "Shoes",
        seller: "Store XYZ",
        listingType: "SELL",
        price: 2800,
        status: "REJECTED",
        boosted: false,
        createdAt: "2025-01-05",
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
