import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import ProductCard from '../components/ProductCard';
import { useLanguage } from '../context/LanguageContext';
import { catalogService } from '../services/portalService';

export default function ProductsPage() {
  const { t, language } = useLanguage();
  const [searchParams, setSearchParams] = useSearchParams();

  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);

  const [search, setSearch] = useState(searchParams.get('search') || '');
  const [categoryId, setCategoryId] = useState(searchParams.get('categoryId') || '');
  const [shgId, setShgId] = useState(searchParams.get('shgId') || '');
  const [minPrice, setMinPrice] = useState(searchParams.get('minPrice') || '');
  const [maxPrice, setMaxPrice] = useState(searchParams.get('maxPrice') || '');
  const [sortBy, setSortBy] = useState(searchParams.get('sortBy') || 'newest');
  const [page, setPage] = useState(0);

  useEffect(() => {
    catalogService.getCategories().then(setCategories).catch(() => {});
  }, []);

  const fetchProducts = (pageNum = 0) => {
    setLoading(true);
    const params = {
      page: pageNum,
      size: 12,
      sortBy
    };
    if (search.trim()) params.search = search.trim();
    if (categoryId) params.categoryId = categoryId;
    if (shgId) params.shgId = shgId;
    if (minPrice) params.minPrice = minPrice;
    if (maxPrice) params.maxPrice = maxPrice;

    catalogService
      .getProducts(params)
      .then((res) => {
        setProducts(res?.content || []);
        setTotalPages(res?.totalPages || 0);
      })
      .catch(() => setProducts([]))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    fetchProducts(page);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [page, sortBy, categoryId, shgId]);

  const handleFilterSubmit = (e) => {
    e.preventDefault();
    setPage(0);
    fetchProducts(0);
  };

  const handleReset = () => {
    setSearch('');
    setCategoryId('');
    setShgId('');
    setMinPrice('');
    setMaxPrice('');
    setSortBy('newest');
    setPage(0);
    setSearchParams({});
  };

  return (
    <div className="container py-4">
      <div className="d-flex flex-column flex-md-row justify-content-between align-items-md-center mb-4 gap-2">
        <div>
          <h2 className="fw-bold text-success mb-1">{t.nav.products}</h2>
          <p className="text-muted small mb-0">{t.common.freeDeliveryNote}</p>
        </div>
        <div className="d-flex align-items-center gap-2">
          <label className="small text-muted text-nowrap">{t.common.sortBy}:</label>
          <select
            className="form-select form-select-sm"
            value={sortBy}
            onChange={(e) => {
              setSortBy(e.target.value);
              setPage(0);
            }}
          >
            <option value="newest">{t.common.sortNewest}</option>
            <option value="price_asc">{t.common.sortPriceAsc}</option>
            <option value="price_desc">{t.common.sortPriceDesc}</option>
            <option value="rating">{t.common.sortRating}</option>
          </select>
        </div>
      </div>

      {/* Filters Bar */}
      <form onSubmit={handleFilterSubmit} className="portal-card p-3 mb-4">
        <div className="row g-2 align-items-center">
          <div className="col-md-4">
            <input
              type="text"
              className="form-control"
              placeholder={t.common.searchPlaceholder}
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>
          <div className="col-md-3">
            <select
              className="form-select"
              value={categoryId}
              onChange={(e) => {
                setCategoryId(e.target.value);
                setPage(0);
              }}
            >
              <option value="">{t.common.allCategories}</option>
              {categories.map((c) => (
                <option key={c.id} value={c.id}>
                  {language === 'mr' ? c.nameMr : c.nameEn}
                </option>
              ))}
            </select>
          </div>
          <div className="col-6 col-md-1">
            <input
              type="number"
              className="form-control"
              placeholder={t.common.minPrice}
              value={minPrice}
              min="0"
              onChange={(e) => setMinPrice(e.target.value)}
            />
          </div>
          <div className="col-6 col-md-1">
            <input
              type="number"
              className="form-control"
              placeholder={t.common.maxPrice}
              value={maxPrice}
              min="0"
              onChange={(e) => setMaxPrice(e.target.value)}
            />
          </div>
          <div className="col-md-3 d-flex gap-2">
            <button type="submit" className="btn btn-portal-primary flex-grow-1">
              <i className="bi bi-search me-1" />
              {t.common.applyFilters}
            </button>
            <button type="button" onClick={handleReset} className="btn btn-outline-secondary">
              {t.common.reset}
            </button>
          </div>
        </div>
      </form>

      {loading ? (
        <div className="text-center py-5">{t.common.loading}</div>
      ) : products.length === 0 ? (
        <div className="portal-card p-5 text-center text-muted">
          <i className="bi bi-inbox fs-1 d-block mb-2" />
          {t.common.noData}
        </div>
      ) : (
        <>
          <div className="row g-4">
            {products.map((product) => (
              <div key={product.id} className="col-sm-6 col-lg-3">
                <ProductCard product={product} />
              </div>
            ))}
          </div>

          {totalPages > 1 && (
            <nav className="mt-4 d-flex justify-content-center">
              <ul className="pagination">
                <li className={`page-item ${page === 0 ? 'disabled' : ''}`}>
                  <button className="page-link" onClick={() => setPage((p) => Math.max(0, p - 1))}>
                    Previous
                  </button>
                </li>
                {Array.from({ length: totalPages }).map((_, idx) => (
                  <li key={idx} className={`page-item ${page === idx ? 'active' : ''}`}>
                    <button className="page-link" onClick={() => setPage(idx)}>
                      {idx + 1}
                    </button>
                  </li>
                ))}
                <li className={`page-item ${page >= totalPages - 1 ? 'disabled' : ''}`}>
                  <button className="page-link" onClick={() => setPage((p) => p + 1)}>
                    Next
                  </button>
                </li>
              </ul>
            </nav>
          )}
        </>
      )}
    </div>
  );
}
