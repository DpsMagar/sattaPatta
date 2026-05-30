"use client";

import { useEffect, useMemo, useRef, useState } from "react";
import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { apiFetch } from "@/src/lib/api";

type MenuItem = {
    label: string;
    href: string;
};

type HeaderMenu = {
    id: string;
    label: string;
    type: "link" | "dropdown";
    href?: string;
    items?: MenuItem[];
};

const headerMenus: HeaderMenu[] = [
    { id: "home", label: "Home", type: "link", href: "/admin" },
    {
        id: "reports",
        label: "Reports",
        type: "dropdown",
        items: [
            { label: "Products", href: "/admin/products" },
            { label: "Users", href: "/admin/users" },
            { label: "Promo Report", href: "/admin/promo-report" },
        ],
    },
    {
        id: "transactions",
        label: "Transactions",
        type: "dropdown",
        items: [
            { label: "Orders", href: "/admin/orders" },
            { label: "Token Report", href: "/admin/token-report" },
        ],
    },
    {
        id: "marketing",
        label: "Marketing",
        type: "dropdown",
        items: [
            { label: "Promo Codes", href: "/admin/promocodes" },
            { label: "Promo Report", href: "/admin/promo-report" },
        ],
    },
    {
        id: "donation",
        label: "Donation",
        type: "dropdown",
        items: [
            { label: "Donation Request", href: "/admin/donation-requests" },
            { label: "Pickup Pending", href: "/admin/pickup-pending" },
            { label: "Donation Pending", href: "/admin/donation-pending" },
            { label: "Donation Report", href: "/admin/donation-report" },
        ],
    },
    {
        id: "recycling",
        label: "Recycle",
        type: "dropdown",
        items: [
            { label: "Recycle Requests", href: "/admin/recycle-requests" },
            { label: "Recycle Pickup", href: "/admin/recycle-pickup" },
            { label: "Recycle Pending", href: "/admin/recycle-pending" },
            { label: "Recycle Report", href: "/admin/recycle-report" },
        ],
    },
    {
        id: "setups",
        label: "Setups",
        type: "dropdown",
        items: [
            { label: "Hero Setup", href: "/admin/setups/hero" },
            { label: "Hero Setup 2", href: "/admin/setups/hero-2" },
            { label: "About Setup", href: "/admin/setups/about" },
            { label: "Blog Setup", href: "/admin/setups/blog" },
        ],
    },
    { id: "settings", label: "Settings", type: "link", href: "/admin/settings" },
];

export default function Sidebar() {
    const pathname = usePathname();
    const router = useRouter();
    const [openMenu, setOpenMenu] = useState<string | null>(null);
    const [adminRole, setAdminRole] = useState<string>("");
    const navRef = useRef<HTMLElement | null>(null);

    useEffect(() => {
        if (typeof window === "undefined") return;
        setAdminRole(localStorage.getItem("sp_admin_role") ?? "");
    }, []);

    const resolvedMenus = useMemo(() => {
        return headerMenus.map((menu) => {
            if (menu.id !== "transactions") {
                return menu;
            }

            const baseItems = menu.items ?? [];
            if (adminRole !== "SUPER_ADMIN") {
                return {
                    ...menu,
                    items: [
                        ...baseItems,
                        { label: "Refund Processing", href: "/admin/refund-processing" },
                    ],
                };
            }

            return {
                ...menu,
                items: [
                    ...baseItems,
                    { label: "Cancellation Processing", href: "/admin/cancellation-requests" },
                    { label: "Refund Processing", href: "/admin/refund-processing" },
                ],
            };
        });
    }, [adminRole]);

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

    const menuHasActiveItem = useMemo(() => {
        const activeMap: Record<string, boolean> = {};
        resolvedMenus.forEach((menu) => {
            if (menu.type === "link" && menu.href) {
                activeMap[menu.id] = pathname === menu.href;
                return;
            }
            activeMap[menu.id] = (menu.items ?? []).some(
                (item) => pathname === item.href || pathname?.startsWith(item.href),
            );
        });
        return activeMap;
    }, [pathname, resolvedMenus]);

    useEffect(() => {
        const onDocClick = (event: MouseEvent) => {
            if (!navRef.current) return;
            if (!navRef.current.contains(event.target as Node)) {
                setOpenMenu(null);
            }
        };
        document.addEventListener("mousedown", onDocClick);
        return () => document.removeEventListener("mousedown", onDocClick);
    }, []);

    return (
        <header className="top-shell">
            <div className="top-shell-inner">
                <div className="brand">SATTAPATTA</div>
                <nav ref={navRef} className="top-nav" aria-label="Admin">
                    {resolvedMenus.map((menu) => {
                        const active = menuHasActiveItem[menu.id];

                        if (menu.type === "link" && menu.href) {
                            return (
                                <Link key={menu.id} href={menu.href} className={`top-menu-link${active ? " active" : ""}`}>
                                    {menu.label}
                                </Link>
                            );
                        }

                        const expanded = openMenu === menu.id;
                        return (
                            <div key={menu.id} className="top-dropdown">
                                <button
                                    className={`top-menu-btn${active ? " active" : ""}`}
                                    type="button"
                                    onClick={() => setOpenMenu((prev) => (prev === menu.id ? null : menu.id))}
                                >
                                    {menu.label}
                                    <span className="chevron">▾</span>
                                </button>
                                {expanded && (
                                    <div className="dropdown-panel">
                                        {(menu.items ?? []).length === 0 && <span className="dropdown-empty">No items yet</span>}
                                        {(menu.items ?? []).map((item) => {
                                            const isItemActive = pathname === item.href || pathname?.startsWith(item.href);
                                            return (
                                                <Link
                                                    key={item.href}
                                                    href={item.href}
                                                    className={`dropdown-link${isItemActive ? " active" : ""}`}
                                                    onClick={() => setOpenMenu(null)}
                                                >
                                                    {item.label}
                                                </Link>
                                            );
                                        })}
                                    </div>
                                )}
                            </div>
                        );
                    })}
                </nav>
                <button className="logout-btn" onClick={handleLogout}>Logout</button>
            </div>
        </header>
    );
}
