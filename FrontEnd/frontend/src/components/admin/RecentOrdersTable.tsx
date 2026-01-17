export default function RecentOrdersTable() {
    return (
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
                </tbody>
            </table>
        </div>
    );
}
