import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import StatusBadge from '../../components/StatusBadge';
import { useAuth } from '../../context/AuthContext';
import { useCart } from '../../context/CartContext';
import { useLanguage } from '../../context/LanguageContext';
import DashboardLayout from '../../layouts/DashboardLayout';
import { notificationService, orderService } from '../../services/portalService';
import { formatCurrency, formatDate } from '../../utils/formatters';

export const customerNavItems = [
  { to: '/customer/dashboard', label: 'Overview', icon: 'bi-speedometer2' },
  { to: '/customer/orders', label: 'My Orders', icon: 'bi-box-seam' },
  { to: '/cart', label: 'Shopping Cart', icon: 'bi-cart3' },
  { to: '/customer/profile', label: 'My Profile & Addresses', icon: 'bi-person-gear' }
];

export default function CustomerDashboardPage() {
  const { user } = useAuth();
  const { itemCount } = useCart();
  const { t } = useLanguage();
  const [orders, setOrders] = useState([]);
  const [notifications, setNotifications] = useState([]);

  useEffect(() => {
    orderService.getMyOrders().then(setOrders).catch(() => {});
    notificationService.getNotifications().then(setNotifications).catch(() => {});
  }, []);

  const totalSpent = orders
    .filter((o) => o.status !== 'CANCELLED')
    .reduce((sum, o) => sum + Number(o.totalAmount || 0), 0);

  return (
    <DashboardLayout
      title={t.dashboards.customerTitle}
      subtitle={`Welcome back, ${user?.fullName}`}
      navItems={customerNavItems}
    >
      <div className="row g-3 mb-4">
        <div className="col-md-4">
          <div className="stat-card">
            <div className="small text-muted">Total Orders</div>
            <div className="fs-3 fw-bold text-success">{orders.length}</div>
          </div>
        </div>
        <div className="col-md-4">
          <div className="stat-card saffron">
            <div className="small text-muted">Cart Items</div>
            <div className="fs-3 fw-bold text-warning-emphasis">{itemCount}</div>
          </div>
        </div>
        <div className="col-md-4">
          <div className="stat-card">
            <div className="small text-muted">Total Spent</div>
            <div className="fs-3 fw-bold text-success">{formatCurrency(totalSpent)}</div>
          </div>
        </div>
      </div>

      <div className="portal-card p-4 mb-4">
        <div className="d-flex justify-content-between align-items-center mb-3">
          <h5 className="fw-bold mb-0">Recent Orders</h5>
          <Link to="/customer/orders" className="btn btn-portal-outline btn-sm">View All</Link>
        </div>
        {orders.length === 0 ? (
          <p className="text-muted mb-0">
            No orders yet. <Link to="/products">Explore handmade products</Link>
          </p>
        ) : (
          <div className="table-responsive">
            <table className="table align-middle mb-0">
              <thead>
                <tr className="small text-muted">
                  <th>Order #</th>
                  <th>Date</th>
                  <th>Total</th>
                  <th>Status</th>
                  <th>Track</th>
                </tr>
              </thead>
              <tbody>
                {orders.slice(0, 5).map((o) => (
                  <tr key={o.id}>
                    <td className="fw-semibold">{o.orderNumber}</td>
                    <td className="small">{formatDate(o.placedAt)}</td>
                    <td className="fw-semibold text-success">{formatCurrency(o.totalAmount)}</td>
                    <td><StatusBadge status={o.status} /></td>
                    <td>
                      <Link to={`/customer/orders/${o.id}`} className="btn btn-sm btn-outline-success">
                        Track
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {notifications.length > 0 && (
        <div className="portal-card p-4">
          <h5 className="fw-bold mb-3">Recent Notifications</h5>
          <div className="d-grid gap-2">
            {notifications.slice(0, 5).map((n) => (
              <div key={n.id} className="p-2 rounded-3 bg-light small d-flex justify-content-between">
                <div>
                  <strong>{n.title}:</strong> {n.message}
                </div>
                <span className="text-muted">{formatDate(n.createdAt)}</span>
              </div>
            ))}
          </div>
        </div>
      )}
    </DashboardLayout>
  );
}
