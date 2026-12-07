import { useEffect, useState } from 'react';
import StatusBadge from '../../components/StatusBadge';
import DashboardLayout from '../../layouts/DashboardLayout';
import { shgService } from '../../services/portalService';
import { formatCurrency, formatDate } from '../../utils/formatters';
import { shgNavItems } from './ShgDashboardPage';

const NEXT_ACTIONS = {
  PLACED: ['CONFIRMED', 'CANCELLED'],
  CONFIRMED: ['PROCESSING', 'SHIPPED', 'CANCELLED'],
  PROCESSING: ['SHIPPED', 'CANCELLED'],
  SHIPPED: ['OUT_FOR_DELIVERY', 'DELIVERED'],
  OUT_FOR_DELIVERY: ['DELIVERED']
};

export default function ShgOrdersPage() {
  const [orders, setOrders] = useState([]);
  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');

  const loadOrders = () => {
    shgService.getOrders().then(setOrders).catch(() => {});
  };

  useEffect(() => {
    loadOrders();
  }, []);

  const handleStatusChange = async (orderId, nextStatus) => {
    let reason = '';
    if (nextStatus === 'CANCELLED') {
      reason = window.prompt('Reason for rejecting/cancelling order:', 'Out of stock') || 'Rejected by SHG';
    }
    try {
      setError('');
      await shgService.updateOrderStatus(orderId, nextStatus, reason);
      setMsg(`Order status updated to ${nextStatus}`);
      loadOrders();
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to update order status');
    }
  };

  return (
    <DashboardLayout title="Manage Customer Orders" subtitle="Confirm, process, ship, and mark orders delivered" navItems={shgNavItems}>
      {msg && <div className="alert alert-success">{msg}</div>}
      {error && <div className="alert alert-danger">{error}</div>}

      {orders.length === 0 ? (
        <div className="portal-card p-5 text-center text-muted">No customer orders received yet.</div>
      ) : (
        <div className="d-grid gap-3">
          {orders.map((order) => (
            <div key={order.id} className="portal-card p-4">
              <div className="d-flex flex-wrap justify-content-between align-items-center border-bottom pb-2 mb-3">
                <div>
                  <strong>{order.orderNumber}</strong> • <span className="small text-muted">{order.customerName}</span>
                  <div className="small text-muted">Placed: {formatDate(order.placedAt)} | {order.shippingFullAddress}</div>
                </div>
                <div className="d-flex align-items-center gap-2">
                  <StatusBadge status={order.status} />
                  <span className="fw-bold text-success">{formatCurrency(order.totalAmount)}</span>
                </div>
              </div>

              <div className="mb-3">
                {order.items?.map((item) => (
                  <div key={item.id} className="d-flex justify-content-between small">
                    <span>{item.productName} × {item.quantity}</span>
                    <span>{formatCurrency(item.lineTotal)}</span>
                  </div>
                ))}
              </div>

              {NEXT_ACTIONS[order.status] && (
                <div className="d-flex flex-wrap gap-2 justify-content-end">
                  {NEXT_ACTIONS[order.status].map((next) => (
                    <button
                      key={next}
                      type="button"
                      onClick={() => handleStatusChange(order.id, next)}
                      className={`btn btn-sm ${next === 'CANCELLED' ? 'btn-outline-danger' : 'btn-portal-primary'}`}
                    >
                      Mark {next.replaceAll('_', ' ')}
                    </button>
                  ))}
                </div>
              )}
            </div>
          ))}
        </div>
      )}
    </DashboardLayout>
  );
}
