import { createApi } from "@reduxjs/toolkit/query/react";
import { baseQuery } from "./baseApi";

export const authApi = createApi({
    reducerPath: "authApi",
    baseQuery,
    endpoints: (builder) => ({
        login: builder.mutation<void, { phone: string; password: string }>({
            query: (body) => ({
                url: "/auth/admin/login",
                method: "POST",
                body,
            }),
        }),

        register: builder.mutation<void, {
            username: string;
            email: string;
            phone: string;
            password: string;
            confirmPassword: string;
        }>({
            query: (body) => ({
                url: "/auth/register",
                method: "POST",
                body,
            }),
        }),

        logout: builder.mutation<void, void>({
            query: () => ({
                url: "/auth/logout",
                method: "POST",
            }),
        }),

        me: builder.query<{ username: string; role: string }, void>({
            query: () => "/user/me",
        }),
    }),
});

export const {
    useLoginMutation,
    useRegisterMutation,
    useLogoutMutation,
    useMeQuery,
} = authApi;
