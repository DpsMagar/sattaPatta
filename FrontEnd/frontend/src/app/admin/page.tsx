"use client";

import { useEffect, useState } from "react";
import StatsGrid from "@/src/components/admin/StatsGrid";
import RecentOrdersTable from "@/src/components/admin/RecentOrdersTable";
import AddProductModal from "@/src/components/admin/addProductModal";
import { apiFetch } from "@/src/lib/api";
import type { DashboardOverview } from "@/src/lib/types";

export default function AdminDashboardPage() {
    const [isModalOpen, setIsModalOpen] = useState(false);
    const [isLoading, setIsLoading] = useState(true);
    const [dashboard, setDashboard] = useState<DashboardOverview | null>(null);
    const [error, setError] = useState<string | null>(null);

    const loadDashboard = async () => {
        setIsLoading(true);
        setError(null);
        try {
            const res = await apiFetch("/admin/dashboard/overview");
            const payload = await res.json();
            setDashboard(payload);
        } catch (error) {
            console.error("Unable to load dashboard", error);
            setError("Unable to load latest metrics right now.");
        } finally {
            setIsLoading(false);
        }
    };

    useEffect(() => {
        loadDashboard();
    }, []);

    const heroStats = [
        {
            label: "Sell-through rate",
            value: "82%",
            detail: "vs. 79% last week",
        },
        {
            label: "Avg. fulfillment",
            value: "1.8 days",
            detail: "NPS 4.9 / 5",
        },
        {
            label: "New sellers onboarded",
            value: dashboard?.summary?.activeSellers?.toString() ?? "--",
            detail: "Awaiting verification",
        },
    ];

    return (
        <>
            <div className="page-header">
                <div>
                    <p className="eyebrow">Operations HQ</p>
                    <h1>Admin control center</h1>
                    <p className="muted">
                        Stay ahead of demand spikes, approvals, and fulfillment SLAs with a live view of the marketplace.
                    </p>
                    {error && <p className="muted" style={{ color: "#b91c1c" }}>{error}</p>}
                </div>
                <div className="header-actions">
                    <button className="ghost-btn" onClick={loadDashboard}>Refresh data</button>
                    <button className="accent-btn" onClick={() => setIsModalOpen(true)}>Add product</button>
                </div>
            </div>

            <section className="hero">
                <div className="hero-card">
                    <div>
                        <p className="eyebrow">Marketplace posture</p>
                        <h2>Confidence level: High</h2>
                        <p className="muted">
                            Inventory velocity and revenue cadence are trending above forecast. Keep the catalog curated and lean.
                        </p>
                    </div>
                    <div className="hero-actions">
                        <button className="btn-primary" onClick={() => setIsModalOpen(true)}>
                            New intake
                        </button>
                        <button className="ghost-btn">Download report</button>
                    </div>
                </div>

                <div className="hero-stats">
                    {heroStats.map((stat) => (
                        <article key={stat.label}>
                            <p className="muted">{stat.label}</p>
                            <h3>{stat.value}</h3>
                            <span>{stat.detail}</span>
                        </article>
                    ))}
                </div>
            </section>

            <div className="dashboard-grid">
                <StatsGrid summary={dashboard?.summary} trend={dashboard?.revenueTrend} loading={isLoading} />

                <section className="panel">
                    <div className="panel-header">
                        <div>
                            <p className="eyebrow">Curation focus</p>
                            <h2>Top performing categories</h2>
                        </div>
                        <button className="ghost-btn">View catalog</button>
                    </div>
                    <div className="category-grid">
                        {(dashboard?.topCategories ?? []).map((category) => (
                            <article key={category.name} className="category-card">
                                <div className="category-ring">
                                    <span>{Math.round(category.contribution * 100)}%</span>
                                </div>
                                <div>
                                    <p className="muted">{category.name}</p>
                                    <h3>{category.listings} listings</h3>
                                    <p className="muted">within SLA</p>
                                </div>
                            </article>
                        ))}
                        {!dashboard?.topCategories?.length && (
                            <p className="muted">Add products to start seeing category breakdowns.</p>
                        )}
                    </div>
                </section>

                <RecentOrdersTable orders={dashboard?.recentOrders ?? []} loading={isLoading} />

                <section className="panel">
                    <div className="panel-header">
                        <div>
                            <p className="eyebrow">Command log</p>
                            <h2>Activity timeline</h2>
                        </div>
                        <button className="ghost-btn">Filter</button>
                    </div>
                    <div className="timeline">
                        {(dashboard?.activityTimeline ?? []).map((activity) => (
                            <div key={activity.title + activity.time} className="timeline-item">
                                <span className="timeline-dot" />
                                <div>
                                    <h4>{activity.title}</h4>
                                    <p>{activity.description}</p>
                                    <span className="muted">{activity.time}</span>
                                </div>
                                <span className="badge neutral">{activity.status}</span>
                            </div>
                        ))}
                        {!dashboard?.activityTimeline?.length && (
                            <p className="muted">No recent platform activity.</p>
                        )}
                    </div>
                </section>
            </div>

            <AddProductModal
                isOpen={isModalOpen}
                onClose={() => setIsModalOpen(false)}
                onCreated={loadDashboard}
            />
        </>
    );
}
