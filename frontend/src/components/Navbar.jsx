import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useCart } from '../context/CartContext';
import { useLanguage } from '../context/LanguageContext';

export default function Navbar() {
  const { isAuthenticated, user, logout } = useAuth();
  const { itemCount } = useCart();
  const { language, setLanguage, t } = useLanguage();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const getDashboardPath = () => {
    if (!user) return '/';
    if (user.role === 'ADMIN') return '/admin/dashboard';
    if (user.role === 'SHG') return '/shg/dashboard';
    return '/customer/dashboard';
  };

  return (
    <nav className="navbar navbar-expand-lg navbar-portal sticky-top py-2">
      <div className="container">
        <Link className="navbar-brand d-flex align-items-center gap-2" to="/">
          <span
            className="d-inline-flex align-items-center justify-content-center rounded-circle text-white fw-bold"
            style={{ width: 38, height: 38, background: 'linear-gradient(135deg, #1b6b3a, #f97316)' }}
          >
            म
          </span>
          <div className="d-flex flex-column lh-sm">
            <span className="brand-title fs-6">{t.brandName}</span>
            <small className="text-muted" style={{ fontSize: '0.7rem' }}>
              {language === 'mr' ? 'ग्रामीण महिला बचत गट बाजारपेठ' : 'Rural Maharashtra SHG Marketplace'}
            </small>
          </div>
        </Link>

        <button
          className="navbar-toggler"
          type="button"
          data-bs-toggle="collapse"
          data-bs-target="#portalNavbar"
          aria-controls="portalNavbar"
          aria-expanded="false"
          aria-label="Toggle navigation"
        >
          <span className="navbar-toggler-icon" />
        </button>

        <div className="collapse navbar-collapse" id="portalNavbar">
          <ul className="navbar-nav me-auto mb-2 mb-lg-0 ms-lg-3 gap-lg-1">
            <li className="nav-item">
              <NavLink className="nav-link" to="/">{t.nav.home}</NavLink>
            </li>
            <li className="nav-item">
              <NavLink className="nav-link" to="/products">{t.nav.products}</NavLink>
            </li>
            <li className="nav-item">
              <NavLink className="nav-link" to="/shg-directory">{t.nav.shgDirectory}</NavLink>
            </li>
            <li className="nav-item">
              <NavLink className="nav-link" to="/how-it-works">{t.nav.howItWorks}</NavLink>
            </li>
            <li className="nav-item">
              <NavLink className="nav-link" to="/about">{t.nav.about}</NavLink>
            </li>
            <li className="nav-item">
              <NavLink className="nav-link" to="/contact">{t.nav.contact}</NavLink>
            </li>
          </ul>

          <div className="d-flex align-items-center gap-2 flex-wrap">
            {/* Language Switcher */}
            <div className="btn-group btn-group-sm" role="group" aria-label="Language switcher">
              <button
                type="button"
                className={`btn ${language === 'en' ? 'btn-success' : 'btn-outline-success'}`}
                onClick={() => setLanguage('en')}
              >
                EN
              </button>
              <button
                type="button"
                className={`btn ${language === 'mr' ? 'btn-warning text-white' : 'btn-outline-warning'}`}
                onClick={() => setLanguage('mr')}
              >
                मराठी
              </button>
            </div>

            {isAuthenticated ? (
              <>
                {user?.role !== 'ADMIN' && (
                  <Link to="/cart" className="btn btn-outline-success btn-sm position-relative">
                    <i className="bi bi-cart3 me-1" />
                    {t.nav.cart}
                    {itemCount > 0 && (
                      <span className="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-warning text-dark">
                        {itemCount}
                      </span>
                    )}
                  </Link>
                )}

                <div className="dropdown">
                  <button
                    className="btn btn-portal-primary btn-sm dropdown-toggle"
                    type="button"
                    data-bs-toggle="dropdown"
                  >
                    <i className="bi bi-person-circle me-1" />
                    {user?.fullName?.split(' ')[0]}
                  </button>
                  <ul className="dropdown-menu dropdown-menu-end shadow-sm border-0">
                    <li>
                      <Link className="dropdown-item" to={getDashboardPath()}>
                        <i className="bi bi-speedometer2 me-2" />
                        {t.nav.dashboard}
                      </Link>
                    </li>
                    {user?.role === 'CUSTOMER' && (
                      <>
                        <li>
                          <Link className="dropdown-item" to="/customer/orders">
                            <i className="bi bi-box-seam me-2" />
                            {t.nav.myOrders}
                          </Link>
                        </li>
                        <li>
                          <Link className="dropdown-item" to="/customer/profile">
                            <i className="bi bi-person me-2" />
                            {t.nav.myProfile}
                          </Link>
                        </li>
                      </>
                    )}
                    <li><hr className="dropdown-divider" /></li>
                    <li>
                      <button className="dropdown-item text-danger" onClick={handleLogout}>
                        <i className="bi bi-box-arrow-right me-2" />
                        {t.nav.logout}
                      </button>
                    </li>
                  </ul>
                </div>
              </>
            ) : (
              <>
                <Link to="/register-shg" className="btn btn-portal-outline btn-sm">
                  {t.nav.registerShg}
                </Link>
                <Link to="/login" className="btn btn-portal-primary btn-sm">
                  {t.nav.login}
                </Link>
                <Link to="/register" className="btn btn-portal-saffron btn-sm">
                  {t.nav.register}
                </Link>
              </>
            )}
          </div>
        </div>
      </div>
    </nav>
  );
}
