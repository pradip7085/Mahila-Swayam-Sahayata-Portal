import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useLanguage } from '../context/LanguageContext';
import { catalogService } from '../services/portalService';

export default function ShgDirectoryPage() {
  const { t } = useLanguage();
  const [shgs, setShgs] = useState([]);
  const [district, setDistrict] = useState('');
  const [loading, setLoading] = useState(true);

  const loadDirectory = (dist) => {
    setLoading(true);
    catalogService
      .getShgDirectory(dist)
      .then((res) => setShgs(res || []))
      .catch(() => setShgs([]))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadDirectory('');
  }, []);

  const handleFilter = (e) => {
    e.preventDefault();
    loadDirectory(district);
  };

  return (
    <div className="container py-4">
      <div className="d-flex flex-column flex-md-row justify-content-between align-items-md-center mb-4 gap-3">
        <div>
          <h2 className="fw-bold text-success mb-1">{t.nav.shgDirectory}</h2>
          <p className="text-muted small mb-0">
            Verified Women Self-Help Groups (Mahila Bachat Gat) across Maharashtra
          </p>
        </div>
        <form onSubmit={handleFilter} className="d-flex gap-2">
          <input
            type="text"
            className="form-control"
            placeholder="Filter by District (e.g., Satara)"
            value={district}
            onChange={(e) => setDistrict(e.target.value)}
          />
          <button type="submit" className="btn btn-portal-primary">Filter</button>
          <button
            type="button"
            className="btn btn-outline-secondary"
            onClick={() => {
              setDistrict('');
              loadDirectory('');
            }}
          >
            Reset
          </button>
        </form>
      </div>

      {loading ? (
        <div className="text-center py-5">{t.common.loading}</div>
      ) : shgs.length === 0 ? (
        <div className="portal-card p-5 text-center text-muted">{t.common.noData}</div>
      ) : (
        <div className="row g-4">
          {shgs.map((shg) => (
            <div key={shg.id} className="col-md-6 col-lg-4">
              <div className="portal-card p-4 h-100 d-flex flex-column">
                <div className="d-flex justify-content-between align-items-start mb-2">
                  <h5 className="fw-bold text-success mb-0">{shg.groupName}</h5>
                  <span className="badge badge-green rounded-pill">
                    <i className="bi bi-patch-check-fill me-1" />
                    Verified
                  </span>
                </div>
                {shg.registrationNumber && (
                  <small className="text-muted mb-2">Reg: {shg.registrationNumber}</small>
                )}
                <p className="small mb-2">
                  <i className="bi bi-geo-alt-fill text-warning me-1" />
                  {shg.village}, Taluka {shg.taluka}, Dist. {shg.district}, {shg.state} - {shg.pincode}
                </p>
                <p className="small text-secondary flex-grow-1">{shg.description}</p>
                <div className="small text-muted mb-3">
                  <div><strong>Contact:</strong> {shg.contactPerson}</div>
                  <div><strong>Members:</strong> {shg.memberCount} | <strong>Products:</strong> {shg.productCount}</div>
                </div>
                <Link to={`/products?shgId=${shg.id}`} className="btn btn-portal-outline btn-sm">
                  Browse Group Products
                </Link>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
