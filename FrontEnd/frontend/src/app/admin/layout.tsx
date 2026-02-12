 "use client";

import Sidebar from "@/src/components/admin/Sidebar";
import { useRouter } from "next/navigation";
import { useEffect, useState } from "react";

export default function AdminLayout({ children }: { children: React.ReactNode }) {
    const router = useRouter();
    const [authorized, setAuthorized] = useState(false);

    useEffect(() => {
        const token = typeof window !== "undefined" ? localStorage.getItem("sp_admin_access") : null;
        if (!token) {
            const redirect = typeof window !== "undefined" ? window.location.pathname : "/admin";
            router.replace(`/login?redirect=${encodeURIComponent(redirect)}`);
            return;
        }
        setAuthorized(true);
    }, [router]);

    if (!authorized) {
        return (
            <div style={{ minHeight: "100vh", display: "flex", alignItems: "center", justifyContent: "center", background: "#050915" }}>
                <p style={{ color: "#9ba7c7" }}>Checking credentials…</p>
            </div>
        );
    }

    return (
        <div className="layout h-screen">
            <Sidebar />
            <main className="main overflow-auto">{children}</main>
        </div>
    );
}
