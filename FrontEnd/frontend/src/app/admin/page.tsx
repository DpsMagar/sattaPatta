// app/admin/page.tsx
"use client";
import {useState} from "react";
import AddProductModal from "@/src/app/admin/addProductModal";

export default function AdminDashboardPage() {
    const [isModalOpen, setIsModalOpen] = useState(false);
    return (
        <>
            <style>{`
        * {
          box-sizing: border-box;
          margin: 0;
          padding: 0;
          font-family: system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif;
        }

        body {
          background: #f4f6f8;
        }

        .layout {
          display: flex;
          min-height: 100vh;
        }

        /* Sidebar */
        .sidebar {
          width: 260px;
          background: #ffffff;
          border-right: 1px solid #e5e7eb;
          display: flex;
          flex-direction: column;
        }

        .logo {
          padding: 20px;
          font-size: 20px;
          font-weight: 600;
        }

        .nav {
          flex: 1;
          padding: 0 12px;
        }

        .nav-item {
          padding: 10px 12px;
          border-radius: 8px;
          font-size: 14px;
          cursor: pointer;
          margin-bottom: 4px;
        }

        .nav-item:hover {
          background: #f1f3f5;
        }

        .logout {
          padding: 16px;
          border-top: 1px solid #e5e7eb;
          color: #dc2626;
          font-size: 14px;
          cursor: pointer;
        }

        /* Main */
        .main {
          flex: 1;
          padding: 24px;
        }

        .header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 24px;
        }

        .header h1 {
          font-size: 24px;
          font-weight: 600;
        }

        .btn {
          background: #111827;
          color: white;
          padding: 10px 16px;
          border-radius: 8px;
          font-size: 14px;
          border: none;
          cursor: pointer;
        }

        /* Stats */
        .stats {
          display: grid;
          grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
          gap: 16px;
          margin-bottom: 32px;
        }

        .stat-card {
          background: white;
          border-radius: 12px;
          padding: 16px;
          border: 1px solid #e5e7eb;
        }

        .stat-title {
          font-size: 13px;
          color: #6b7280;
        }

        .stat-value {
          font-size: 24px;
          font-weight: 600;
          margin-top: 4px;
        }

        /* Tables */
        .tables {
          display: grid;
          grid-template-columns: 1fr 1fr;
          gap: 24px;
        }

        .card {
          background: white;
          border-radius: 12px;
          padding: 16px;
          border: 1px solid #e5e7eb;
        }

        .card h2 {
          font-size: 16px;
          margin-bottom: 12px;
        }

        table {
          width: 100%;
          border-collapse: collapse;
          font-size: 14px;
        }

        thead {
          color: #6b7280;
          border-bottom: 1px solid #e5e7eb;
        }

        th, td {
          padding: 10px 0;
          text-align: left;
        }

        tbody tr {
          border-bottom: 1px solid #f1f3f5;
        }

        tbody tr:last-child {
          border-bottom: none;
        }

        .center {
          text-align: center;
        }

        .badge {
          padding: 4px 8px;
          border-radius: 999px;
          font-size: 12px;
        }

        .success {
          background: #dcfce7;
          color: #166534;
        }

        .warning {
          background: #fef9c3;
          color: #854d0e;
        }

        .danger {
          background: #fee2e2;
          color: #991b1b;
        }

        .small-btn {
          background: #111827;
          color: white;
          padding: 6px 10px;
          border-radius: 6px;
          font-size: 12px;
          border: none;
          cursor: pointer;
        }

        @media (max-width: 900px) {
          .sidebar {
            display: none;
          }

          .tables {
            grid-template-columns: 1fr;
          }
        }
      `}</style>

            <div className="layout">
                {/* Sidebar */}
                <aside className="sidebar">
                    <div className="logo">Thrift Admin</div>

                    <nav className="nav">
                        {[
                            "Dashboard",
                            "Products",
                            "Categories",
                            "Orders",
                            "Users",
                            "Inventory",
                            "Payments",
                            "Settings",
                        ].map((item) => (
                            <div key={item} className="nav-item">
                                {item}
                            </div>
                        ))}
                    </nav>

                    <div className="logout">Logout</div>
                </aside>

                {/* Main */}
                <main className="main">
                    <div className="header">
                        <h1>Dashboard</h1>
                        <button className="btn" onClick={() => setIsModalOpen(true)}>
                            + Add Product
                        </button>

                    </div>

                    {/* Stats */}
                    <div className="stats">
                        <div className="stat-card">
                            <div className="stat-title">Total Products</div>
                            <div className="stat-value">1,248</div>
                        </div>
                        <div className="stat-card">
                            <div className="stat-title">Orders Today</div>
                            <div className="stat-value">86</div>
                        </div>
                        <div className="stat-card">
                            <div className="stat-title">Revenue</div>
                            <div className="stat-value">$3,420</div>
                        </div>
                        <div className="stat-card">
                            <div className="stat-title">Low Stock Items</div>
                            <div className="stat-value">12</div>
                        </div>
                    </div>

                    {/* Tables */}
                    <div className="tables">
                        {/* Recent Orders */}
                        <div className="card">
                            <h2>Recent Orders</h2>
                            <table>
                                <thead>
                                <tr>
                                    <th>Order</th>
                                    <th className="center">Customer</th>
                                    <th className="center">Total</th>
                                    <th className="center">Status</th>
                                </tr>
                                </thead>
                                <tbody>
                                <tr>
                                    <td>#ORD-1021</td>
                                    <td className="center">Aarav</td>
                                    <td className="center">$120</td>
                                    <td className="center">
                                        <span className="badge success">Completed</span>
                                    </td>
                                </tr>
                                <tr>
                                    <td>#ORD-1022</td>
                                    <td className="center">Nisha</td>
                                    <td className="center">$80</td>
                                    <td className="center">
                                        <span className="badge warning">Pending</span>
                                    </td>
                                </tr>
                                <tr>
                                    <td>#ORD-1023</td>
                                    <td className="center">Suman</td>
                                    <td className="center">$210</td>
                                    <td className="center">
                                        <span className="badge danger">Cancelled</span>
                                    </td>
                                </tr>
                                </tbody>
                            </table>
                        </div>

                        {/* Low Inventory */}
                        <div className="card">
                            <h2>Low Inventory</h2>
                            <table>
                                <thead>
                                <tr>
                                    <th>Product</th>
                                    <th className="center">Stock</th>
                                    <th className="center">Action</th>
                                </tr>
                                </thead>
                                <tbody>
                                <tr>
                                    <td>Vintage Denim Jacket</td>
                                    <td className="center">3</td>
                                    <td className="center">
                                        <button className="small-btn">Restock</button>
                                    </td>
                                </tr>
                                <tr>
                                    <td>Retro Hoodie</td>
                                    <td className="center">5</td>
                                    <td className="center">
                                        <button className="small-btn">Restock</button>
                                    </td>
                                </tr>
                                <tr>
                                    <td>Leather Boots</td>
                                    <td className="center">2</td>
                                    <td className="center">
                                        <button className="small-btn">Restock</button>
                                    </td>
                                </tr>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </main>
            </div>

            <AddProductModal
                isOpen={isModalOpen}
                onClose={() => setIsModalOpen(false)}
            />
        </>
    );

}
