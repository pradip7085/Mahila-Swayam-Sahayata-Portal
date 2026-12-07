import { useEffect, useState } from 'react';
import { Link, useLocation, useParams } from 'react-router-dom';
import StatusBadge from '../../components/StatusBadge';
import { useLanguage } from '../../context/LanguageContext';
import DashboardLayout from '../../layouts/DashboardLayout';
import { orderService } from '../../services/portalService';
import { ORDER_STEPS, formatCurrency, formatDate } from '../../utils/formatters';
import { customerNavItems } from './CustomerDashboardPage';

export default function OrderTrackingPage() {
  const { id } = useParams();
  const location = useLocation();
  const { t } = useLanguage();
  const [order, setOrder] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    orderService
      .getOrderById(id)
      .then(setOrder)
      .catch(() => {})
      .finally(() => setLoading(false));
  }, [id]);

  if (loading) return <div className="container py-5 text-center">{t.common.loading}</div>;
  if (!order) return <div className="container py-5 alert alert-danger">Order not found.</div>;

  const currentIdx = ORDER_STEPS.indexOf(order.status);

  return (
    <DashboardLayout title={`${t.orders.trackOrder}: ${order.orderNumber}`} navItems={customerNavItems}>
      {location.state?.newlyPlaced && (
        <div className="alert alert-success">
          <i className="bi bi-check-circle-fill me-2" />
          {t.checkout.orderSuccess} Order Number: <strong>{order.orderNumber}</strong>
        </div>
      )}

      <div className="portal-card p-4 mb-4">
        <div className="d-flex justify-content-between align-items-center mb-4">
          <div>
            <h5 className="fw-bold mb-1">Order {order.orderNumber}</h5>
            <small className="text-muted">Placed on {formatDate(order.placedAt)}</small>
          </div>
          <StatusBadge status={order.status} />
        </div>

        {order.status === 'CANCELLED' ? (
          <div className="alert alert-danger">
            This order was cancelled. Reason: {order.cancellationReason || 'Cancelled'}
          </div>
        ) : (
          <div className="mt-3">
            {ORDER_STEPS.map((step, idx) => {
              const completed = idx <= currentIdx;
              const active = idx === currentIdx;
              return (
                <div
                  key={step}
                  className={`timeline-step ${completed ? 'completed' : ''} ${active ? 'active' : ''}`}
                >
                  <span className="timeline-dot" />
                  <div className={`fw-semibold ${completed ? 'text-success' : 'text-muted'}`}>
                    {step.replaceAll('_', ' ')}
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </div>

      <div className="row g-4">
        <div className="col-md-6">
          <div className="portal-card p-4 h-100">
            <h6 className="fw-bold mb-2">Delivery Address</h6>
            <div className="fw-semibold">{order.shippingRecipientName}</div>
            <div className="small text-muted">{order.shippingPhone}</div>
            <p className="small mb-0 mt-1">{order.shippingFullAddress}</p>
          </div>
        </div>
        <div className="col-md-6">
          <div className="portal-card p-4 h-100">
            <h6 className="fw-bold mb-2">Payment &amp; Totals</h6>
            <div className="small d-flex justify-content-between">
              <span>Method:</span><strong>{order.paymentMethod}</strong>
            </div>
            <div className="small d-flex justify-content-between">
              <span>Payment Status:</span><strong>{order.payment?.paymentStatus}</strong>
            </div>
            <div className="small d-flex justify-content-between">
              <span>Subtotal:</span><span>{formatCurrency(order.subtotalAmount)}</span>
            </div>
            <div className="small d-flex justify-content-between">
              <span>Delivery:</span><span>{formatCurrency(order.deliveryCharge)}</span>
            </div>
            <hr className="my-2" />
            <div className="d-flex justify-content-between fw-bold text-success">
              <span>Total:</span><span>{formatCurrency(order.totalAmount)}</span>
            </div>
          </div>
        </div>
      </div>

      <div className="mt-3">
        <Link to="/customer/orders" className="btn btn-portal-outline btn-sm">← Back to My Orders</Link>
      </div>
    </DashboardLayout>
  );
}
