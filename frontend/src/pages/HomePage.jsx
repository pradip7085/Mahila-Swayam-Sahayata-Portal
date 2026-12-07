import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import ProductCard from '../components/ProductCard';
import { useLanguage } from '../context/LanguageContext';
import { catalogService } from '../services/portalService';

export default function HomePage() {
  const { t, language } = useLanguage();
  const [categories, setCategories] = useState([]);
  const [featuredProducts, setFeaturedProducts] = useState([]);
  const [shgs, setShgs] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      catalogService.getCategories(),
      catalogService.getProducts({ size: 8, sortBy: 'newest' }),
      catalogService.getShgDirectory()
    ])
      .then(([cats, prods, groups]) => {
        setCategories(cats || []);
        setFeaturedProducts(prods?.content || []);
        setShgs((groups || []).slice(0, 3));
      })
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  return (
    <div>
      {/* Hero Banner */}
      <section className="hero-section py-5">
        <div className="container py-lg-4">
          <div className="row align-items-center g-5">
            <div className="col-lg-7">
              <span className="badge badge-saffron rounded-pill px-3 py-2 mb-3">
                <i className="bi bi-stars me-1" />
                {t.hero.badge}
              </span>
              <h1 className="display-5 fw-bold text-dark mb-3">{t.hero.title}</h1>
              <p className="lead text-muted mb-4">{t.hero.subtitle}</p>
              <div className="d-flex flex-wrap gap-3">
                <Link to="/products" className="btn btn-portal-primary btn-lg px-4">
                  <i className="bi bi-bag-check me-2" />
                  {t.hero.exploreBtn}
                </Link>
                <Link to="/register-shg" className="btn btn-portal-saffron btn-lg px-4">
                  <i className="bi bi-people me-2" />
                  {t.hero.joinShgBtn}
                </Link>
              </div>
              <div className="row g-3 mt-4 pt-2">
                <div className="col-6 col-sm-3">
                  <div className="fw-bold fs-4 text-success">100%</div>
                  <div className="small text-muted">{t.hero.directIncome}</div>
                </div>
                <div className="col-6 col-sm-3">
                  <div className="fw-bold fs-4 text-success">{shgs.length || 2}+</div>
                  <div className="small text-muted">{t.hero.verifiedGroups}</div>
                </div>
                <div className="col-6 col-sm-3">
                  <div className="fw-bold fs-4 text-warning-emphasis">36</div>
                  <div className="small text-muted">{t.hero.districtsCovered}</div>
                </div>
                <div className="col-6 col-sm-3">
                  <div className="fw-bold fs-4 text-success">COD</div>
                  <div className="small text-muted">Maharashtra Delivery</div>
                </div>
              </div>
            </div>

            <div className="col-lg-5">
              <div className="portal-card p-4 bg-white">
                <div className="row g-3 text-center">
                  <div className="col-6">
                    <div className="p-3 rounded-4 bg-success-subtle">
                      <img src="/images/products/bamboo-basket.svg" alt="Bamboo" className="img-fluid rounded-3 mb-2" />
                      <small className="fw-semibold text-success-emphasis">Handicrafts</small>
                    </div>
                  </div>
                  <div className="col-6">
                    <div className="p-3 rounded-4 bg-warning-subtle">
                      <img src="/images/products/kolhapuri-masala.svg" alt="Masala" className="img-fluid rounded-3 mb-2" />
                      <small className="fw-semibold text-warning-emphasis">Homemade Food</small>
                    </div>
                  </div>
                  <div className="col-6">
                    <div className="p-3 rounded-4 bg-warning-subtle">
                      <img src="/images/products/festive-toran.svg" alt="Toran" className="img-fluid rounded-3 mb-2" />
                      <small className="fw-semibold text-warning-emphasis">Festive Decor</small>
                    </div>
                  </div>
                  <div className="col-6">
                    <div className="p-3 rounded-4 bg-success-subtle">
                      <img src="/images/products/forest-honey.svg" alt="Honey" className="img-fluid rounded-3 mb-2" />
                      <small className="fw-semibold text-success-emphasis">Organic Goods</small>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Categories Section */}
      <section className="container py-5">
        <div className="d-flex justify-content-between align-items-center mb-4">
          <div>
            <h3 className="fw-bold mb-1">
              {language === 'mr' ? 'उत्पादन श्रेणी' : 'Shop by Category'}
            </h3>
            <p className="text-muted small mb-0">
              {language === 'mr'
                ? 'ग्रामीण कारागीर आणि महिला बचत गटांनी तयार केलेल्या श्रेणी'
                : 'Authentic categories crafted by rural Mahila Bachat Gats'}
            </p>
          </div>
          <Link to="/products" className="btn btn-portal-outline btn-sm">
            {t.nav.products} <i className="bi bi-arrow-right ms-1" />
          </Link>
        </div>

        <div className="row g-3">
          {categories.map((cat) => (
            <div key={cat.id} className="col-6 col-md-4 col-lg-3">
              <Link
                to={`/products?categoryId=${cat.id}`}
                className="portal-card portal-card-hover p-3 d-flex align-items-center gap-3 text-decoration-none text-dark"
              >
                <div
                  className="rounded-3 d-flex align-items-center justify-content-center flex-shrink-0"
                  style={{ width: 46, height: 46, backgroundColor: '#e8f5ee', color: '#1b6b3a' }}
                >
                  <i className={`bi ${cat.iconName || 'bi-tag'} fs-5`} />
                </div>
                <div>
                  <div className="fw-semibold small">
                    {language === 'mr' ? cat.nameMr : cat.nameEn}
                  </div>
                  <small className="text-muted" style={{ fontSize: '0.75rem' }}>
                    {language === 'mr' ? cat.nameEn : cat.nameMr}
                  </small>
                </div>
              </Link>
            </div>
          ))}
        </div>
      </section>

      {/* Featured Products */}
      <section className="py-5" style={{ backgroundColor: '#f8faf9' }}>
        <div className="container">
          <div className="d-flex justify-content-between align-items-center mb-4">
            <div>
              <h3 className="fw-bold mb-1">
                {language === 'mr' ? 'निवडक हस्तनिर्मित उत्पादने' : 'Featured Handmade Products'}
              </h3>
              <p className="text-muted small mb-0">{t.common.freeDeliveryNote}</p>
            </div>
            <Link to="/products" className="btn btn-portal-primary btn-sm">
              {t.hero.exploreBtn}
            </Link>
          </div>

          {loading ? (
            <div className="text-center py-5">{t.common.loading}</div>
          ) : (
            <div className="row g-4">
              {featuredProducts.map((product) => (
                <div key={product.id} className="col-sm-6 col-lg-3">
                  <ProductCard product={product} />
                </div>
              ))}
            </div>
          )}
        </div>
      </section>

      {/* Featured SHGs */}
      <section className="container py-5">
        <div className="d-flex justify-content-between align-items-center mb-4">
          <div>
            <h3 className="fw-bold mb-1">
              {language === 'mr' ? 'प्रमाणित महिला बचत गट' : 'Verified Self-Help Groups'}
            </h3>
            <p className="text-muted small mb-0">
              {language === 'mr'
                ? 'महाराष्ट्रातील ग्रामीण महिलांच्या संघटनांना पाठिंबा द्या'
                : 'Meet the verified rural women collectives behind every creation'}
            </p>
          </div>
          <Link to="/shg-directory" className="btn btn-portal-outline btn-sm">
            {t.nav.shgDirectory}
          </Link>
        </div>

        <div className="row g-4">
          {shgs.map((shg) => (
            <div key={shg.id} className="col-md-4">
              <div className="portal-card p-4 h-100 d-flex flex-column">
                <div className="d-flex justify-content-between align-items-start mb-2">
                  <h5 className="fw-bold text-success mb-0">{shg.groupName}</h5>
                  <span className="badge badge-green rounded-pill">
                    <i className="bi bi-patch-check-fill me-1" />
                    Verified
                  </span>
                </div>
                <p className="small text-muted mb-2">
                  <i className="bi bi-geo-alt me-1 text-warning" />
                  {shg.village}, {shg.taluka}, {shg.district}
                </p>
                <p className="small text-secondary flex-grow-1">{shg.description}</p>
                <div className="d-flex justify-content-between align-items-center pt-2 border-top small">
                  <span>{shg.memberCount} Members • {shg.productCount} Products</span>
                  <Link to={`/products?shgId=${shg.id}`} className="fw-semibold text-success text-decoration-none">
                    View Products →
                  </Link>
                </div>
              </div>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
