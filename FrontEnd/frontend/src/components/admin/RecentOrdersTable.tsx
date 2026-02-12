"use client"

import type { RecentOrder } from "@/src/lib/types";

type RecentOrdersTableProps = {
    orders: RecentOrder[];
    loading?: boolean;
};

const statusClassMap: Record<string, string> = {
    COMPLETED: "success",
    SUCCESS: "success",
    PAID: "success",
    PROCESSING: "warning",
    PENDING: "neutral",
    REQUESTED: "warning",
    CANCELLED: "danger",
    FAILED: "danger",
};

const formatCurrency = (value: number) =>
    `$${value.toLocaleString("en-US", { minimumFractionDigits: 2 })}`;

export default function RecentOrdersTable({ orders, loading }: RecentOrdersTableProps) {
    return (
        <section className="panel">
            <div className="panel-header">
                <div>
                    <p className="eyebrow">Fulfillment</p>
                    <h2>Recent orders</h2>
                </div>
                <button className="ghost-btn">View all</button>
            </div>

            <div className="table-wrapper">
                <table>
                    <thead>
                    <tr>
                        <th>Order #</th>
                        <th>Customer</th>
                        <th>Total</th>
                        <th>Fee</th>
                        <th>Status</th>
                        <th>Placed</th>
                    </tr>
                    </thead>
                    <tbody>
                    {(loading ? new Array(5).fill(null) : orders).map((order, idx) => (
                        <tr key={order?.orderNumber ?? idx}>
                            <td>{order?.orderNumber ?? <span className="skeleton" />}</td>
                            <td>{order?.customerName ?? <span className="skeleton" />}</td>
                            <td>{order ? formatCurrency(order.total) : <span className="skeleton" />}</td>
                            <td>{order ? formatCurrency(order.marketplaceFee) : <span className="skeleton" />}</td>
                            <td>
                                {order ? (
                                    <span className={`badge ${statusClassMap[order.status] ?? "neutral"}`}>
                                            {order.status}
                                        </span>
                                ) : (
                                    <span className="skeleton" />
                                )}
                            </td>
                            <td>
                                {order
                                    ? new Date(order.orderedAt).toLocaleDateString("en-IN", {
                                        month: "short",
                                        day: "numeric",
                                    })
                                    : <span className="skeleton" />}
                            </td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            </div>
        </section>
    );
}

