const stats = [
    { title: "Active Products", value: "1,248" },
    { title: "Listing", value: "86" },
    { title: "Transaction", value: "$3,420" },
    { title: "Orders", value: "12" },
];

export default function StatsGrid() {
    return (
        <div className="stats">
            {stats.map((stat) => (
                <div key={stat.title} className="stat-card">
                    <div className="stat-title">{stat.title}</div>
                    <div className="stat-value">{stat.value}</div>
                </div>
            ))}
        </div>
    );
}
