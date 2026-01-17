const navItems = [
    "Dashboard",
    "Products",
    "Categories",
    "Orders",
    "Users",
    "Inventory",
    "Payments",
    "Settings",
];

export default function Sidebar() {
    return (
        <aside className="sidebar">
            <div className="logo">Thrift Admin</div>

            <nav className="nav">
                {navItems.map((item) => (
                    <div key={item} className="nav-item">
                        {item}
                    </div>
                ))}
            </nav>

            <div className="logout">Logout</div>
        </aside>
    );
}
