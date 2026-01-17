const stats = [
    { title: "Total Products", value: "1,248" },
    { title: "Orders Today", value: "86" },
    { title: "Revenue", value: "$3,420" },
    { title: "Low Stock Items", value: "12" },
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
