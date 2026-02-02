"use client";

import Link from "next/link";

const navItems = [
    { label: "Dashboard", href: "/admin" },
    { label: "Products", href: "/admin/products" },
    // { label: "Product Approval", href: "/admin/product-approval" },
    { label: "Orders", href: "/admin/orders" },
    { label: "Users", href: "/admin/users" },
    { label: "Settings", href: "/admin/settings" },
];

export default function Sidebar() {
    return (
        <aside className="sidebar">
            <Link href="/admin" className="logo">
                Thrift Admin
            </Link>
            <nav className="nav flex flex-col">
                {navItems.map(({ label, href }) => (
                    <Link key={label} href={href} className="nav-item">
                        {label}
                    </Link>
                ))}
            </nav>

            <button className="logout">Logout</button>
        </aside>
    );
}
