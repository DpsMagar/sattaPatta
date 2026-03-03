"use client";

import Sidebar from "@/src/components/admin/Sidebar";
import { usePathname, useRouter } from "next/navigation";
import { useEffect, useMemo, useState } from "react";

const labels: Record<string, string> = {
    admin: "Home",
    products: "Products",
    orders: "Orders",
    users: "Users",
    settings: "Settings",
};

export default function AdminLayout({ children }: { children: React.ReactNode }) {
    const router = useRouter();
    const pathname = usePathname();
    const [mounted, setMounted] = useState(false);
    const [authorized, setAuthorized] = useState(false);

    useEffect(() => {
        setMounted(true);
    }, []);

    useEffect(() => {
        if (!mounted) return;

        const token = localStorage.getItem("sp_admin_access");
        if (!token) {
            const redirect = window.location.pathname || "/admin";
            router.replace(`/login?redirect=${encodeURIComponent(redirect)}`);
            return;
        }
        setAuthorized(true);
    }, [router, mounted]);

    const breadcrumb = useMemo(() => {
        const parts = (pathname || "/admin").split("/").filter(Boolean);
        const trail = parts.map((part) => labels[part] ?? part);
        return trail.join(" / ");
    }, [pathname]);

    if (!mounted || !authorized) {
        return (
            <div className="auth-wait">
                <p>Checking credentials...</p>
            </div>
        );
    }

    return (
        <div className="admin-app">
            <Sidebar />
            <div className="content-wrap">
                <div className="crumb-row">{breadcrumb}</div>
                <main className="admin-main">{children}</main>
            </div>
        </div>
    );
}
