"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";

const navItems = [
    { label: "Dashboard", href: "/admin" },
    { label: "Products", href: "/admin/products" },
    { label: "Orders", href: "/admin/orders" },
    { label: "Users", href: "/admin/users" },
    { label: "Settings", href: "/admin/settings" },
];

export default function Sidebar() {
    const pathname = usePathname();

    return (
        <aside className="sidebar">
            <Link href="/admin" className="logo">
                SattaPatta HQ
            </Link>

            <nav className="nav">
                {navItems.map(({ label, href }) => {
                    const isActive = pathname === href || (href !== "/admin" && pathname?.startsWith(href));
                    return (
                        <Link
                            key={label}
                            href={href}
                            className="nav-item"
                            style={isActive ? { background: "rgba(17,24,39,0.08)", fontWeight: 600 } : undefined}
                        >
                            {label}
                        </Link>
                    );
                })}
            </nav>

            <div>
                <p className="muted" style={{ marginBottom: 8 }}>Ops lead</p>
                <strong>Anaya Desai</strong>
                <p className="muted">Shift · 09:00 - 17:00</p>
            </div>

            <button className="logout">Logout</button>
        </aside>
    );
}
