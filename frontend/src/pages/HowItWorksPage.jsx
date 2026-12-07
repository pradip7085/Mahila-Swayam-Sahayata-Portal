import { Link } from 'react-router-dom';
import { useLanguage } from '../context/LanguageContext';

export default function HowItWorksPage() {
  const { t } = useLanguage();

  const shgSteps = [
    { icon: 'bi-person-plus', title: '1. Register Your SHG', desc: 'Submit your Bachat Gat details, village/taluka/district, and contact info.' },
    { icon: 'bi-patch-check', title: '2. Admin Verification', desc: 'Platform administrators verify group authenticity before unlocking product listings.' },
    { icon: 'bi-box-seam', title: '3. List Handmade Products', desc: 'Add product photos, pricing, and stock. Admin approves listings for quality assurance.' },
    { icon: 'bi-currency-rupee', title: '4. Fulfill Orders & Earn', desc: 'Confirm customer orders, update delivery stages, and track monthly sales reports.' }
  ];

  const buyerSteps = [
    { icon: 'bi-search', title: '1. Browse & Filter', desc: 'Search authentic rural products by category, price, or verified SHG.' },
    { icon: 'bi-cart3', title: '2. Persistent Cart', desc: 'Add handmade goods to your database-backed shopping cart anytime.' },
    { icon: 'bi-geo-alt', title: '3. Checkout with COD', desc: 'Enter your delivery address and place orders securely with Cash on Delivery.' },
    { icon: 'bi-truck', title: '4. Live Order Tracking', desc: 'Track status from Placed to Delivered and rate your favorite artisans.' }
  ];

  return (
    <div className="container py-5">
      <div className="text-center mb-5">
        <h2 className="fw-bold text-success">{t.nav.howItWorks}</h2>
        <p className="text-muted">Simple, transparent workflow for both Mahila Bachat Gats and Customers</p>
      </div>

      <h4 className="fw-bold mb-3 text-success">For Women Self-Help Groups (महिला बचत गटांसाठी)</h4>
      <div className="row g-4 mb-5">
        {shgSteps.map((s) => (
          <div key={s.title} className="col-md-6 col-lg-3">
            <div className="portal-card p-4 h-100">
              <i className={`bi ${s.icon} fs-2 text-success mb-3 d-block`} />
              <h6 className="fw-bold">{s.title}</h6>
              <p className="small text-muted mb-0">{s.desc}</p>
            </div>
          </div>
        ))}
      </div>

      <h4 className="fw-bold mb-3 text-warning-emphasis">For Customers (ग्राहकांसाठी)</h4>
      <div className="row g-4 mb-4">
        {buyerSteps.map((s) => (
          <div key={s.title} className="col-md-6 col-lg-3">
            <div className="portal-card p-4 h-100">
              <i className={`bi ${s.icon} fs-2 text-warning-emphasis mb-3 d-block`} />
              <h6 className="fw-bold">{s.title}</h6>
              <p className="small text-muted mb-0">{s.desc}</p>
            </div>
          </div>
        ))}
      </div>

      <div className="text-center mt-4 d-flex justify-content-center gap-3">
        <Link to="/register-shg" className="btn btn-portal-saffron">{t.nav.registerShg}</Link>
        <Link to="/products" className="btn btn-portal-primary">{t.hero.exploreBtn}</Link>
      </div>
    </div>
  );
}
