import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useCart } from '../context/CartContext';
import { useLanguage } from '../context/LanguageContext';
import { catalogService } from '../services/portalService';
import { formatCurrency, formatDate, resolveImageUrl } from '../utils/formatters';

export default function ProductDetailsPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { isAuthenticated, user } = useAuth();
  const { addToCart } = useCart();
  const { language, t } = useLanguage();

  const [product, setProduct] = useState(null);
  const [reviews, setReviews] = useState([]);
  const [selectedImage, setSelectedImage] = useState(null);
  const [quantity, setQuantity] = useState(1);
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  const [rating, setRating] = useState(5);
  const [reviewTitle, setReviewTitle] = useState('');
  const [reviewComment, setReviewComment] = useState('');

  const loadData = () => {
    setLoading(true);
    Promise.all([catalogService.getProductById(id), catalogService.getReviews(id)])
      .then(([prod, revs]) => {
        setProduct(prod);
        setReviews(revs || []);
        setSelectedImage(prod.images?.[0]?.imageUrl || null);
      })
      .catch(() => setError('Product not found or unavailable.'))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadData();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id]);

  const handleAddToCart = async () => {
    if (!isAuthenticated) {
      navigate('/login');
      return;
    }
    try {
      setError('');
      await addToCart(product.id, quantity);
      setMessage(t.common.addedToCart);
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to add item to cart');
    }
  };

  const handleReviewSubmit = async (e) => {
    e.preventDefault();
    try {
      setError('');
      await catalogService.submitReview(product.id, {
        rating: Number(rating),
        title: reviewTitle,
        comment: reviewComment
      });
      setReviewTitle('');
      setReviewComment('');
      setMessage('Review submitted!');
      loadData();
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to submit review');
    }
  };

  if (loading) return <div className="container py-5 text-center">{t.common.loading}</div>;
  if (!product) return <div className="container py-5 alert alert-danger">{error}</div>;

  const displayName = language === 'mr' && product.nameMr ? product.nameMr : product.name;
  const hasDiscount =
    product.discountPrice && Number(product.discountPrice) < Number(product.price);

  return (
    <div className="container py-4">
      <nav aria-label="breadcrumb" className="mb-3">
        <ol className="breadcrumb small">
          <li className="breadcrumb-item"><Link to="/">{t.nav.home}</Link></li>
          <li className="breadcrumb-item"><Link to="/products">{t.nav.products}</Link></li>
          <li className="breadcrumb-item active">{displayName}</li>
        </ol>
      </nav>

      {message && <div className="alert alert-success">{message}</div>}
      {error && <div className="alert alert-danger">{error}</div>}

      <div className="row g-4">
        <div className="col-lg-6">
          <div className="portal-card p-3">
            <img
              src={resolveImageUrl(selectedImage)}
              alt={displayName}
              className="img-fluid rounded-4 w-100"
              style={{ maxHeight: 400, objectFit: 'cover' }}
            />
            {product.images?.length > 1 && (
              <div className="d-flex gap-2 mt-3 flex-wrap">
                {product.images.map((img) => (
                  <img
                    key={img.id}
                    src={resolveImageUrl(img.imageUrl)}
                    alt="thumb"
                    onClick={() => setSelectedImage(img.imageUrl)}
                    className={`rounded-3 border ${selectedImage === img.imageUrl ? 'border-success border-2' : ''}`}
                    style={{ width: 70, height: 70, objectFit: 'cover', cursor: 'pointer' }}
                  />
                ))}
              </div>
            )}
          </div>
        </div>

        <div className="col-lg-6">
          <div className="portal-card p-4 h-100">
            <span className="badge badge-green rounded-pill mb-2">
              {language === 'mr' ? product.categoryNameMr : product.categoryNameEn}
            </span>
            <h2 className="fw-bold mb-2">{displayName}</h2>

            <div className="d-flex align-items-center gap-3 mb-3 small text-muted">
              <span>
                <i className="bi bi-star-fill text-warning me-1" />
                {Number(product.averageRating || 0).toFixed(1)} ({product.reviewCount} reviews)
              </span>
              <span>•</span>
              <span className={product.stockQuantity > 0 ? 'text-success fw-semibold' : 'text-danger fw-semibold'}>
                {product.stockQuantity > 0 ? `${t.common.inStock} (${product.stockQuantity})` : t.common.outOfStock}
              </span>
            </div>

            <div className="d-flex align-items-baseline gap-3 mb-3">
              <span className="fs-2 fw-bold text-success">
                {formatCurrency(product.effectivePrice)}
              </span>
              {hasDiscount && (
                <span className="fs-5 text-muted text-decoration-line-through">
                  {formatCurrency(product.price)}
                </span>
              )}
              <span className="text-muted">/ {product.unit}</span>
            </div>

            <p className="text-secondary mb-4">{product.description}</p>

            <div className="p-3 rounded-4 bg-success-subtle mb-4">
              <div className="fw-semibold text-success-emphasis">
                <i className="bi bi-shop me-2" />
                Crafted by: {product.shgGroupName}
              </div>
              <small className="text-muted">
                Village: {product.shgVillage}, District: {product.shgDistrict}, Maharashtra
              </small>
            </div>

            {user?.role !== 'ADMIN' && (
              <div className="d-flex align-items-center gap-3">
                <div className="input-group" style={{ width: 130 }}>
                  <button
                    className="btn btn-outline-secondary"
                    type="button"
                    onClick={() => setQuantity((q) => Math.max(1, q - 1))}
                  >
                    -
                  </button>
                  <input type="text" className="form-control text-center" value={quantity} readOnly />
                  <button
                    className="btn btn-outline-secondary"
                    type="button"
                    onClick={() => setQuantity((q) => Math.min(product.stockQuantity || 1, q + 1))}
                  >
                    +
                  </button>
                </div>
                <button
                  type="button"
                  disabled={product.stockQuantity <= 0}
                  onClick={handleAddToCart}
                  className="btn btn-portal-primary btn-lg flex-grow-1"
                >
                  <i className="bi bi-cart-plus me-2" />
                  {t.common.addToCart}
                </button>
              </div>
            )}
          </div>
        </div>
      </div>

      {/* Reviews Section */}
      <div className="row g-4 mt-4">
        <div className="col-lg-7">
          <div className="portal-card p-4">
            <h4 className="fw-bold mb-3">Customer Reviews ({reviews.length})</h4>
            {reviews.length === 0 ? (
              <p className="text-muted">No reviews yet. Be the first to review this handmade product!</p>
            ) : (
              <div className="d-grid gap-3">
                {reviews.map((rev) => (
                  <div key={rev.id} className="border-bottom pb-3">
                    <div className="d-flex justify-content-between align-items-center">
                      <span className="fw-semibold">{rev.reviewerName}</span>
                      <small className="text-muted">{formatDate(rev.createdAt)}</small>
                    </div>
                    <div className="text-warning small my-1">
                      {'★'.repeat(rev.rating)}{'☆'.repeat(5 - rev.rating)}
                      {rev.verifiedPurchase && (
                        <span className="badge badge-green ms-2">Verified Purchase</span>
                      )}
                    </div>
                    {rev.title && <div className="fw-semibold small">{rev.title}</div>}
                    <p className="small text-secondary mb-0">{rev.comment}</p>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>

        <div className="col-lg-5">
          <div className="portal-card p-4">
            <h5 className="fw-bold mb-3">Write a Review</h5>
            {!isAuthenticated ? (
              <p className="small text-muted">
                Please <Link to="/login">login</Link> to submit a product review.
              </p>
            ) : (
              <form onSubmit={handleReviewSubmit} className="d-grid gap-3">
                <div>
                  <label className="form-label small fw-semibold">Rating</label>
                  <select className="form-select" value={rating} onChange={(e) => setRating(e.target.value)}>
                    <option value={5}>5 - Excellent</option>
                    <option value={4}>4 - Very Good</option>
                    <option value={3}>3 - Good</option>
                    <option value={2}>2 - Fair</option>
                    <option value={1}>1 - Poor</option>
                  </select>
                </div>
                <div>
                  <label className="form-label small fw-semibold">Review Title</label>
                  <input
                    type="text"
                    className="form-control"
                    value={reviewTitle}
                    onChange={(e) => setReviewTitle(e.target.value)}
                    placeholder="e.g., Authentic handmade quality"
                  />
                </div>
                <div>
                  <label className="form-label small fw-semibold">Comment</label>
                  <textarea
                    className="form-control"
                    rows={3}
                    value={reviewComment}
                    onChange={(e) => setReviewComment(e.target.value)}
                    placeholder="Share your experience..."
                  />
                </div>
                <button type="submit" className="btn btn-portal-saffron">Submit Review</button>
              </form>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
