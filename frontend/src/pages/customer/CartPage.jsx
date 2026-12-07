import { Link } from 'react-router-dom';
import { useCart } from '../../context/CartContext';
import { useLanguage } from '../../context/LanguageContext';
import { formatCurrency, resolveImageUrl } from '../../utils/formatters';

export default function CartPage() {
  const { cart, loading, updateQuantity, removeItem } = useCart();
  const { t, language } = useLanguage();

  if (loading) return <div className="container py-5 text-center">{t.common.loading}</div>;

  const items = cart?.items || [];

  return (
    <div className="container py-4">
      <h2 className="fw-bold text-success mb-4">
        <i className="bi bi-cart3 me-2" />
        {t.cart.title}
      </h2>

      {items.length === 0 ? (
        <div className="portal-card p-5 text-center">
          <i className="bi bi-bag-x fs-1 text-muted d-block mb-3" />
          <h5 className="text-muted mb-3">{t.cart.empty}</h5>
          <Link to="/products" className="btn btn-portal-primary">{t.cart.browseNow}</Link>
        </div>
      ) : (
        <div className="row g-4">
          <div className="col-lg-8">
            <div className="portal-card p-3 d-grid gap-3">
              {items.map((item) => (
                <div key={item.id} className="d-flex flex-column flex-sm-row align-items-sm-center gap-3 border-bottom pb-3">
                  <img
                    src={resolveImageUrl(item.imageUrl)}
                    alt={item.productName}
                    className="rounded-3 border"
                    style={{ width: 90, height: 90, objectFit: 'cover' }}
                  />
                  <div className="flex-grow-1">
                    <Link to={`/products/${item.productId}`} className="fw-semibold text-dark text-decoration-none">
                      {language === 'mr' && item.productNameMr ? item.productNameMr : item.productName}
                    </Link>
                    <div className="small text-muted">{item.shgGroupName}</div>
                    <div className="fw-semibold text-success mt-1">{formatCurrency(item.unitPrice)}</div>
                  </div>
                  <div className="d-flex align-items-center gap-2">
                    <div className="input-group input-group-sm" style={{ width: 110 }}>
                      <button
                        className="btn btn-outline-secondary"
                        disabled={item.quantity <= 1}
                        onClick={() => updateQuantity(item.id, item.quantity - 1)}
                      >
                        -
                      </button>
                      <input type="text" className="form-control text-center" value={item.quantity} readOnly />
                      <button
                        className="btn btn-outline-secondary"
                        disabled={item.quantity >= item.availableStock}
                        onClick={() => updateQuantity(item.id, item.quantity + 1)}
                      >
                        +
                      </button>
                    </div>
                    <button
                      type="button"
                      onClick={() => removeItem(item.id)}
                      className="btn btn-outline-danger btn-sm"
                    >
                      <i className="bi bi-trash" />
                    </button>
                  </div>
                  <div className="fw-bold text-end" style={{ minWidth: 90 }}>
                    {formatCurrency(item.lineTotal)}
                  </div>
                </div>
              ))}
            </div>
          </div>

          <div className="col-lg-4">
            <div className="portal-card p-4">
              <h5 className="fw-bold mb-3">Order Summary</h5>
              <div className="d-flex justify-content-between mb-2">
                <span className="text-muted">{t.cart.subtotal}</span>
                <span>{formatCurrency(cart.subtotal)}</span>
              </div>
              <div className="d-flex justify-content-between mb-2">
                <span className="text-muted">{t.cart.delivery}</span>
                <span>
                  {Number(cart.estimatedDeliveryCharge) === 0 ? (
                    <span className="text-success fw-semibold">{t.cart.free}</span>
                  ) : (
                    formatCurrency(cart.estimatedDeliveryCharge)
                  )}
                </span>
              </div>
              <hr />
              <div className="d-flex justify-content-between fs-5 fw-bold mb-3">
                <span>{t.cart.total}</span>
                <span className="text-success">{formatCurrency(cart.estimatedTotal)}</span>
              </div>
              <small className="text-muted d-block mb-3">{t.common.freeDeliveryNote}</small>
              <Link to="/checkout" className="btn btn-portal-saffron btn-lg w-100">
                {t.cart.proceedCheckout}
              </Link>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
