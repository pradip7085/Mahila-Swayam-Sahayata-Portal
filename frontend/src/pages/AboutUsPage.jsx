import { Link } from 'react-router-dom';
import { useLanguage } from '../context/LanguageContext';

export default function AboutUsPage() {
  const { language, t } = useLanguage();

  return (
    <div className="container py-5">
      <div className="row align-items-center g-5 mb-5">
        <div className="col-lg-6">
          <span className="badge badge-green rounded-pill px-3 py-2 mb-3">{t.nav.about}</span>
          <h1 className="fw-bold text-success mb-3">
            {language === 'mr'
              ? 'ग्रामीण महिलांच्या स्वावलंबनाची डिजिटल चळवळ'
              : 'Digital Marketplace for Rural Women Self-Help Groups'}
          </h1>
          <p className="text-secondary">
            {language === 'mr'
              ? 'महाराष्ट्रातील खेड्यापाड्यातील महिला बचत गट उत्तम दर्जाचे घरगुती खाद्यपदार्थ, हस्तकला आणि सेंद्रिय उत्पादने तयार करतात. त्यांना थेट ग्राहकांपर्यंत पोहोचवून आर्थिक स्वावलंबन मिळवून देणे हे या पोर्टलचे ध्येय आहे.'
              : 'Across rural Maharashtra, thousands of Mahila Bachat Gats craft exceptional homemade foods, traditional handicrafts, handloom textiles, and organic goods. Mahila Swayam Sahayata Portal eliminates middlemen and connects these verified collectives directly with customers across India.'}
          </p>
          <Link to="/products" className="btn btn-portal-primary mt-2">
            {t.hero.exploreBtn}
          </Link>
        </div>
        <div className="col-lg-6">
          <div className="portal-card p-4">
            <div className="row g-3">
              <div className="col-6">
                <div className="stat-card">
                  <div className="fw-bold fs-3 text-success">Verified</div>
                  <small className="text-muted">Admin-vetted SHG sellers</small>
                </div>
              </div>
              <div className="col-6">
                <div className="stat-card saffron">
                  <div className="fw-bold fs-3 text-warning-emphasis">Fair Pay</div>
                  <small className="text-muted">Direct income to women groups</small>
                </div>
              </div>
              <div className="col-6">
                <div className="stat-card saffron">
                  <div className="fw-bold fs-3 text-warning-emphasis">मराठी + EN</div>
                  <small className="text-muted">Bilingual rural-friendly UI</small>
                </div>
              </div>
              <div className="col-6">
                <div className="stat-card">
                  <div className="fw-bold fs-3 text-success">Authentic</div>
                  <small className="text-muted">Pure &amp; handmade quality</small>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
