"use client";

import Sidebar from "@/src/components/admin/Sidebar";
import { usePathname, useRouter } from "next/navigation";
import { useEffect, useMemo } from "react";

const labels: Record<string, string> = {
    admin: "Home",
    products: "Products",
    orders: "Orders",
    "cancellation-requests": "Cancellation Requests",
    "refund-processing": "Refund Processing",
    "token-report": "Token Report",
    promocodes: "Promo Codes",
    "promo-report": "Promo Report",
    users: "Users",
    "donation-requests": "Donation Request",
    "pickup-pending": "Pickup Pending",
    "donation-pending": "Donation Pending",
    "donation-report": "Donation Report",
    "recycle-requests": "Recycle Requests",
    "recycle-pickup": "Recycle Pickup",
    "recycle-pending": "Recycle Pending",
    "recycle-report": "Recycle Report",
    settings: "Settings",
    setups: "Setups",
    hero: "Hero Setup",
    about: "About Setup",
    blog: "Blog Setup",
};

export default function AdminLayout({ children }: { children: React.ReactNode }) {
    const router = useRouter();
    const pathname = usePathname();
    const hasToken = typeof window !== "undefined" && Boolean(localStorage.getItem("sp_admin_access"));

    useEffect(() => {
        if (typeof window === "undefined") return;
        if (!hasToken) {
            const redirect = window.location.pathname || "/admin";
            router.replace(`/login?redirect=${encodeURIComponent(redirect)}`);
        }
    }, [router, hasToken]);

    const breadcrumb = useMemo(() => {
        const parts = (pathname || "/admin").split("/").filter(Boolean);
        const trail = parts.map((part) => labels[part] ?? part);
        return trail.join(" / ");
    }, [pathname]);

    if (!hasToken) {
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
