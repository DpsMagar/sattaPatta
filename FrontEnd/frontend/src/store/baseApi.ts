import { fetchBaseQuery } from "@reduxjs/toolkit/query/react";

const getAccessToken = () =>
    typeof window !== "undefined" ? localStorage.getItem("sp_admin_access") : null;

export const baseQuery = fetchBaseQuery({
    baseUrl: process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080/api",
    credentials: "omit",
    prepareHeaders: (headers) => {
        const token = getAccessToken();
        if (token) {
            headers.set("Authorization", `Bearer ${token}`);
        }
        if (!headers.has("Content-Type")) {
            headers.set("Content-Type", "application/json");
        }
        return headers;
    },
});
