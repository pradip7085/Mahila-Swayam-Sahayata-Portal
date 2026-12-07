import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import StatusBadge from '../../components/StatusBadge';
import { useLanguage } from '../../context/LanguageContext';
import DashboardLayout from '../../layouts/DashboardLayout';
import { orderService } from '../../services/portalService';
import { formatCurrency, formatDate } from '../../utils/formatters';
import { customerNavItems } from './CustomerDashboardPage';

export default function CustomerOrdersPage() {
  const { t } = useLanguage();
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');

  const loadOrders = () => {
    setLoading(true);
    orderService
      .getMyOrders()
      .then(setOrders)
      .catch(() => {})
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadOrders();
  }, []);

  const handleCancel = async (orderId) => {
    const reason = window.prompt('Reason for cancelling order:', 'Ordered by mistake');
    if (reason === null) return;
    try {
      setError('');
      await orderService.cancelOrder(orderId, reason);
      setMsg('Order cancelled and stock restored.');
      loadOrders();
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to cancel order');
    }
  };

  return (
    <DashboardLayout title={t.orders.myOrdersTitle} subtitle="View order history, track delivery, or cancel eligible orders" navItems={customerNavItems}>
      {msg && <div className="alert alert-success">{msg}</div>}
      {error && <div className="alert alert-danger">{error}</div>}

      {loading ? (
        <div className="text-center py-5">{t.common.loading}</div>
      ) : orders.length === 0 ? (
        <div className="portal-card p-5 text-center">
          <p className="text-muted">You haven&apos;t placed any orders yet.</p>
          <Link to="/products" className="btn btn-portal-primary">{t.hero.exploreBtn}</Link>
        </div>
      ) : (
        <div className="d-grid gap-3">
          {orders.map((order) => (
            <div key={order.id} className="portal-card p-4">
              <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 border-bottom pb-3 mb-3">
                <div>
                  <div className="fw-bold fs-5">{order.orderNumber}</div>
                  <small className="text-muted">{t.orders.placedOn}: {formatDate(order.placedAt)} • {order.paymentMethod}</small>
                </div>
                <div className="d-flex align-items-center gap-2">
                  <StatusBadge status={order.status} />
                  <span className="fw-bold text-success fs-5">{formatCurrency(order.totalAmount)}</span>
                </div>
              </div>

              <div className="d-grid gap-2 mb-3">
                {order.items?.map((item) => (
                  <div key={item.id} className="d-flex justify-content-between small">
                    <span>{item.productName} ({item.shgGroupName}) × {item.quantity}</span>
                    <span className="fw-semibold">{formatCurrency(item.lineTotal)}</span>
                  </div>
                ))}
              </div>

              <div className="d-flex gap-2 justify-content-end">
                <Link to={`/customer/orders/${order.id}`} className="btn btn-portal-primary btn-sm">
                  <i className="bi bi-truck me-1" />
                  {t.orders.trackOrder}
                </Link>
                {(order.status === 'PLACED' || order.status === 'CONFIRMED') && (
                  <button
                    type="button"
                    onClick={() => handleCancel(order.id)}
                    className="btn btn-outline-danger btn-sm"
                  >
                    {t.orders.cancelOrder}
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </DashboardLayout>
  );
}
