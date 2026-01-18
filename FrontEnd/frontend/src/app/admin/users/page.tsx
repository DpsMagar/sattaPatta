"use client";

import { DataGrid, GridColDef } from "@mui/x-data-grid";
import { Button, Chip, Stack } from "@mui/material";

const columns: GridColDef[] = [
    { field: "id", headerName: "ID", width: 80 },

    { field: "name", headerName: "Name", flex: 1 },

    { field: "email", headerName: "Email", flex: 1 },

    {
        field: "role",
        headerName: "Role",
        width: 140,
        renderCell: (params) => (
            <Chip
                label={params.value}
                color={
                    params.value === "ADMIN"
                        ? "secondary"
                        : params.value === "SELLER"
                            ? "primary"
                            : "default"
                }
                size="small"
            />
        ),
    },

    {
        field: "status",
        headerName: "Status",
        width: 140,
        renderCell: (params) => (
            <Chip
                label={params.value}
                color={
                    params.value === "ACTIVE"
                        ? "success"
                        : params.value === "SUSPENDED"
                            ? "warning"
                            : "error"
                }
                size="small"
            />
        ),
    },

    {
        field: "tokens",
        headerName: "Tokens",
        width: 100,
        type: "number",
    },

    {
        field: "registeredAt",
        headerName: "Registered At",
        width: 160,
    },

    {
        field: "actions",
        headerName: "Actions",
        width: 220,
        sortable: false,
        filterable: false,
        renderCell: (params) => (
            <Stack direction="row" spacing={1}>
                <Button
                    size="small"
                    variant="outlined"
                    onClick={() => {
                        console.log("View user", params.row.id);
                    }}
                >
                    View
                </Button>

                <Button
                    size="small"
                    color="warning"
                    onClick={() => {
                        console.log("Suspend user", params.row.id);
                    }}
                >
                    Suspend
                </Button>

                <Button
                    size="small"
                    color="error"
                    onClick={() => {
                        console.log("Ban user", params.row.id);
                    }}
                >
                    Ban
                </Button>
            </Stack>
        ),
    },
];

const rows = [
    {
        id: 1,
        name: "Alice Johnson",
        email: "alice@test.com",
        role: "USER",
        status: "ACTIVE",
        tokens: 12,
        registeredAt: "2025-01-10",
    },
    {
        id: 2,
        name: "Bob Smith",
        email: "bob@test.com",
        role: "SELLER",
        status: "SUSPENDED",
        tokens: 3,
        registeredAt: "2024-12-05",
    },
    {
        id: 3,
        name: "Admin User",
        email: "admin@test.com",
        role: "ADMIN",
        status: "ACTIVE",
        tokens: 0,
        registeredAt: "2024-11-01",
    },
];

export default function Page() {
    return (
        <div style={{ height: 520, width: "100%" }}>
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
