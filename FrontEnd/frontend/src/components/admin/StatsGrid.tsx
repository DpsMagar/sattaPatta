"use client"

import type { DashboardSummary, TrendPoint } from "@/src/lib/types";

type StatsGridProps = {
    summary?: DashboardSummary;
    trend?: TrendPoint[];
    loading?: boolean;
};

const formatCurrency = (value?: number) =>
    value !== undefined ? `$${value.toLocaleString("en-US", { minimumFractionDigits: 2 })}` : "--";

export default function StatsGrid({ summary, trend, loading }: StatsGridProps) {
    const chartPoints = (trend?.length ? trend : Array.from({ length: 6 }, (_, idx) => ({
        label: ["JAN", "FEB", "MAR", "APR", "MAY", "JUN"][idx],
        value: 0,
    })));
    const latestTrendValue = chartPoints.at(-1)?.value ?? 0;
    const items = [
        {
            label: "Total Products",
            value: summary?.totalProducts?.toLocaleString() ?? "--",
            change: "+18%",
            subLabel: "vs. last week",
        },
        {
            label: "Live Listings",
            value: summary?.liveListings?.toLocaleString() ?? "--",
            change: "+6.2%",
            subLabel: "conversion rate",
        },
        {
            label: "Weekly Revenue",
            value: formatCurrency(summary?.weeklyRevenue),
            change: "+12.4%",
            subLabel: "top trending categories",
        },
        {
            label: "Avg. Order Value",
            value: formatCurrency(summary?.averageOrderValue),
            change: "+3.1%",
            subLabel: "across 6 orders",
        },
    ];

    return (
        <section className="panel">
            <div className="panel-header">
                <div>
                    <p className="eyebrow">Realtime overview</p>
                    <h2>Marketplace pulse</h2>
                    <p className="muted">
                        Live metrics summarizing the last 24 hours across the platform.
                    </p>
                </div>
                <div className="trend-meta">
                    <span className="dot online" />
                    Synced <span className="muted">2 minutes ago</span>
                </div>
            </div>

            <div className="stats-grid">
                {items.map((item) => (
                    <article key={item.label} className="stat-card">
                        <div className="stat-card-header">
                            <p className="stat-label">{item.label}</p>
                            <span className="stat-pill">Live</span>
                        </div>
                        <p className="stat-value">
                            {loading ? <span className="skeleton" /> : item.value}
                        </p>
                        <div className="stat-footer">
                            <span className="stat-change">{item.change}</span>
                            <span className="muted">{item.subLabel}</span>
                        </div>
                    </article>
                ))}
            </div>

            <div className="trend-chart">
                <div className="trend-chart-header">
                    <p>Revenue trend</p>
                    <strong>{formatCurrency(latestTrendValue)}</strong>
                </div>
                <div className="trend-line">
                    {chartPoints.map((point, idx) => (
                        <div key={point.label ?? idx} className="trend-point">
                            <div
                                className="trend-bar"
                                style={{ height: `${((point.value ?? 0) / 400) * 100}%` }}
                            />
                            <span>{point.label}</span>
                        </div>
                    ))}
                </div>
            </div>
        </section>
    );
}





