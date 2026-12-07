import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useCart } from '../context/CartContext';
import { useLanguage } from '../context/LanguageContext';
import { formatCurrency, resolveImageUrl } from '../utils/formatters';

export default function ProductCard({ product }) {
  const { isAuthenticated, user } = useAuth();
  const { addToCart } = useCart();
  const { language, t } = useLanguage();
  const navigate = useNavigate();
  const [adding, setAdding] = useState(false);
  const [feedback, setFeedback] = useState('');

  const displayName = language === 'mr' && product.nameMr ? product.nameMr : product.name;
  const categoryName = language === 'mr' ? product.categoryNameMr : product.categoryNameEn;
  const primaryImg = product.images && product.images.length > 0 ? product.images[0].imageUrl : null;
  const hasDiscount =
    product.discountPrice && Number(product.discountPrice) < Number(product.price);

  const handleAddToCart = async (e) => {
    e.preventDefault();
    if (!isAuthenticated) {
      navigate('/login');
      return;
    }
    if (user?.role === 'ADMIN') return;
    try {
      setAdding(true);
      await addToCart(product.id, 1);
      setFeedback(t.common.addedToCart);
      setTimeout(() => setFeedback(''), 2000);
    } catch (err) {
      setFeedback(err.response?.data?.message || 'Unable to add');
      setTimeout(() => setFeedback(''), 2500);
    } finally {
      setAdding(false);
    }
  };

  return (
    <div className="portal-card portal-card-hover h-100 d-flex flex-column">
      <Link to={`/products/${product.id}`} className="product-img-box text-decoration-none">
        <img src={resolveImageUrl(primaryImg)} alt={displayName} />
      </Link>
      <div className="p-3 d-flex flex-column flex-grow-1">
        <div className="d-flex justify-content-between align-items-center mb-2">
          <span className="badge badge-green rounded-pill px-2 py-1 small">{categoryName}</span>
          {Number(product.averageRating) > 0 && (
            <span className="small fw-semibold text-warning-emphasis">
              <i className="bi bi-star-fill text-warning me-1" />
              {Number(product.averageRating).toFixed(1)}
            </span>
          )}
        </div>

        <Link to={`/products/${product.id}`} className="text-decoration-none text-dark">
          <h6 className="fw-semibold mb-1">{displayName}</h6>
        </Link>

        <p className="small text-muted mb-2">
          <i className="bi bi-shop me-1 text-success" />
          {product.shgGroupName} • {product.shgDistrict}
        </p>

        <div className="mt-auto">
          <div className="d-flex align-items-baseline gap-2 mb-2">
            <span className="fs-5 fw-bold text-success">
              {formatCurrency(product.effectivePrice)}
            </span>
            {hasDiscount && (
              <span className="small text-muted text-decoration-line-through">
                {formatCurrency(product.price)}
              </span>
            )}
            <small className="text-muted">/ {product.unit}</small>
          </div>

          {feedback && (
            <div className="small text-success fw-medium mb-1">
              <i className="bi bi-check-circle me-1" />
              {feedback}
            </div>
          )}

          <div className="d-flex gap-2">
            <Link
              to={`/products/${product.id}`}
              className="btn btn-portal-outline btn-sm flex-grow-1"
            >
              {t.common.viewDetails}
            </Link>
            {user?.role !== 'ADMIN' && (
              <button
                type="button"
                disabled={product.stockQuantity <= 0 || adding}
                onClick={handleAddToCart}
                className="btn btn-portal-primary btn-sm flex-grow-1"
              >
                {product.stockQuantity <= 0 ? (
                  t.common.outOfStock
                ) : (
                  <>
                    <i className="bi bi-cart-plus me-1" />
                    {t.common.addToCart}
                  </>
                )}
              </button>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
