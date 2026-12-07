import { Link } from 'react-router-dom';
import { useLanguage } from '../context/LanguageContext';

export default function Footer() {
  const { t, language } = useLanguage();

  return (
    <footer className="footer-portal pt-5 pb-4 mt-5">
      <div className="container">
        <div className="row g-4">
          <div className="col-lg-4">
            <h5 className="text-white fw-bold mb-2">{t.brandName}</h5>
            <p className="small text-secondary-emphasis opacity-75">
              {t.brandTagline}. {language === 'mr'
                ? 'महाराष्ट्रातील ग्रामीण महिला बचत गटांच्या हस्तनिर्मित उत्पादनांना थेट डिजिटल बाजारपेठ.'
                : 'Connecting verified Mahila Bachat Gats across rural Maharashtra directly with conscious buyers.'}
            </p>
          </div>
          <div className="col-6 col-lg-2">
            <h6 className="text-white fw-semibold mb-3">Quick Links</h6>
            <ul className="list-unstyled small d-grid gap-2">
              <li><Link to="/products">{t.nav.products}</Link></li>
              <li><Link to="/shg-directory">{t.nav.shgDirectory}</Link></li>
              <li><Link to="/how-it-works">{t.nav.howItWorks}</Link></li>
              <li><Link to="/about">{t.nav.about}</Link></li>
            </ul>
          </div>
          <div className="col-6 col-lg-3">
            <h6 className="text-white fw-semibold mb-3">SHG &amp; Buyers</h6>
            <ul className="list-unstyled small d-grid gap-2">
              <li><Link to="/register-shg">{t.nav.registerShg}</Link></li>
              <li><Link to="/register">{t.nav.register}</Link></li>
              <li><Link to="/login">{t.nav.login}</Link></li>
              <li><Link to="/contact">{t.nav.contact}</Link></li>
            </ul>
          </div>
          <div className="col-lg-3">
            <h6 className="text-white fw-semibold mb-3">Maharashtra Support Desk</h6>
            <p className="small mb-1 opacity-75">
              <i className="bi bi-geo-alt me-2 text-warning" />
              Pune &amp; Satara Rural Empowerment Hub, Maharashtra
            </p>
            <p className="small mb-1 opacity-75">
              <i className="bi bi-envelope me-2 text-warning" />
              support@mahilaportal.in
            </p>
            <p className="small mb-0 opacity-75">
              <i className="bi bi-telephone me-2 text-warning" />
              +91 20 2450 8800
            </p>
          </div>
        </div>
        <hr className="border-secondary my-4" />
        <div className="d-flex flex-column flex-md-row justify-content-between align-items-center small opacity-75">
          <span>© {new Date().getFullYear()} {t.brandName}. All rights reserved.</span>
          <span>Made with pride for Rural Women Empowerment • महाराष्ट्र</span>
        </div>
      </div>
    </footer>
  );
}
