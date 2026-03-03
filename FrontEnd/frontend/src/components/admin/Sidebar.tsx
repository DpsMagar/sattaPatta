"use client";

import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { apiFetch } from "@/src/lib/api";

const navItems = [
    { label: "Home", href: "/admin" },
    { label: "Products", href: "/admin/products" },
    { label: "Orders", href: "/admin/orders" },
    { label: "Users", href: "/admin/users" },
    { label: "Settings", href: "/admin/settings" },
];

export default function Sidebar() {
    const pathname = usePathname();
    const router = useRouter();

    const handleLogout = async () => {
        try {
            await apiFetch("/auth/logout", { method: "POST" });
        } catch {
            // ignore network errors
        } finally {
            if (typeof window !== "undefined") {
                localStorage.removeItem("sp_admin_access");
                localStorage.removeItem("sp_admin_refresh");
                localStorage.removeItem("sp_admin_role");
                localStorage.removeItem("sp_admin_username");
                document.cookie = "access_token=; Max-Age=0; path=/;";
                document.cookie = "refresh_token=; Max-Age=0; path=/api/auth/refresh;";
            }
            router.push("/login");
        }
    };

    return (
        <header className="top-shell">
            <div className="top-shell-inner">
                <div className="brand">SATTAPATTA</div>
                <nav className="top-nav" aria-label="Admin">
                    {navItems.map(({ label, href }) => {
                        const isActive = pathname === href || (href !== "/admin" && pathname?.startsWith(href));
                        return (
                            <Link
                                key={href}
                                href={href}
                                className={`top-nav-item${isActive ? " active" : ""}`}
                            >
                                {label}
                            </Link>
                        );
                    })}
                </nav>
                <button className="logout-btn" onClick={handleLogout}>Logout</button>
            </div>
        </header>
    );
}
