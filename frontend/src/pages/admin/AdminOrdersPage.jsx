import { useEffect, useState } from 'react';
import StatusBadge from '../../components/StatusBadge';
import DashboardLayout from '../../layouts/DashboardLayout';
import { adminService } from '../../services/portalService';
import { formatCurrency, formatDate } from '../../utils/formatters';
import { adminNavItems } from './AdminDashboardPage';

export default function AdminOrdersPage() {
  const [orders, setOrders] = useState([]);

  useEffect(() => {
    adminService.getOrders().then(setOrders).catch(() => {});
  }, []);

  return (
    <DashboardLayout title="Order Management" subtitle="Monitor all customer orders across verified SHGs" navItems={adminNavItems}>
      <div className="portal-card p-3">
        <div className="table-responsive">
          <table className="table align-middle mb-0">
            <thead>
              <tr className="small text-muted">
                <th>Order #</th>
                <th>Customer</th>
                <th>Date</th>
                <th>Payment</th>
                <th>Total</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {orders.map((o) => (
                <tr key={o.id}>
                  <td className="fw-semibold">{o.orderNumber}</td>
                  <td className="small">{o.customerName}</td>
                  <td className="small">{formatDate(o.placedAt)}</td>
                  <td className="small">{o.paymentMethod} ({o.payment?.paymentStatus || 'PENDING'})</td>
                  <td className="fw-semibold text-success">{formatCurrency(o.totalAmount)}</td>
                  <td><StatusBadge status={o.status} /></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </DashboardLayout>
  );
}
