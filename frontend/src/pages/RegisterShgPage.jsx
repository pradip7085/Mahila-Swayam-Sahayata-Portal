import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useLanguage } from '../context/LanguageContext';

export default function RegisterShgPage() {
  const { registerShg } = useAuth();
  const { t, language } = useLanguage();
  const navigate = useNavigate();

  const [form, setForm] = useState({
    groupName: '',
    registrationNumber: '',
    village: '',
    taluka: '',
    district: '',
    state: 'Maharashtra',
    pincode: '',
    contactPerson: '',
    mobileNumber: '',
    email: '',
    password: '',
    description: '',
    preferredLanguage: language
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      await registerShg(form);
      navigate('/shg/dashboard');
    } catch (err) {
      const valErrors = err.response?.data?.data;
      if (valErrors && typeof valErrors === 'object') {
        setError(Object.values(valErrors).join(', '));
      } else {
        setError(err.response?.data?.message || 'SHG Registration failed');
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container py-5">
      <div className="row justify-content-center">
        <div className="col-lg-8">
          <div className="portal-card p-4 p-md-5">
            <span className="badge badge-saffron rounded-pill mb-2">Mahila Bachat Gat Onboarding</span>
            <h3 className="fw-bold text-success mb-1">{t.auth.registerShgTitle}</h3>
            <p className="small text-muted mb-4">
              Register your Self-Help Group. Once verified by our administrator, your group can list and sell handmade products across Maharashtra.
            </p>
            {error && <div className="alert alert-danger small">{error}</div>}

            <form onSubmit={handleSubmit} className="row g-3">
              <div className="col-md-8">
                <label className="form-label small fw-semibold">{t.auth.groupName} *</label>
                <input
                  type="text"
                  required
                  className="form-control"
                  value={form.groupName}
                  onChange={(e) => setForm({ ...form, groupName: e.target.value })}
                />
              </div>
              <div className="col-md-4">
                <label className="form-label small fw-semibold">{t.auth.regNumber}</label>
                <input
                  type="text"
                  className="form-control"
                  value={form.registrationNumber}
                  onChange={(e) => setForm({ ...form, registrationNumber: e.target.value })}
                />
              </div>

              <div className="col-md-4">
                <label className="form-label small fw-semibold">{t.auth.village} *</label>
                <input
                  type="text"
                  required
                  className="form-control"
                  value={form.village}
                  onChange={(e) => setForm({ ...form, village: e.target.value })}
                />
              </div>
              <div className="col-md-4">
                <label className="form-label small fw-semibold">{t.auth.taluka} *</label>
                <input
                  type="text"
                  required
                  className="form-control"
                  value={form.taluka}
                  onChange={(e) => setForm({ ...form, taluka: e.target.value })}
                />
              </div>
              <div className="col-md-4">
                <label className="form-label small fw-semibold">{t.auth.district} *</label>
                <input
                  type="text"
                  required
                  className="form-control"
                  value={form.district}
                  onChange={(e) => setForm({ ...form, district: e.target.value })}
                />
              </div>

              <div className="col-md-4">
                <label className="form-label small fw-semibold">{t.auth.state} *</label>
                <input
                  type="text"
                  required
                  className="form-control"
                  value={form.state}
                  onChange={(e) => setForm({ ...form, state: e.target.value })}
                />
              </div>
              <div className="col-md-4">
                <label className="form-label small fw-semibold">{t.auth.pincode} *</label>
                <input
                  type="text"
                  required
                  pattern="\d{6}"
                  className="form-control"
                  value={form.pincode}
                  onChange={(e) => setForm({ ...form, pincode: e.target.value })}
                />
              </div>
              <div className="col-md-4">
                <label className="form-label small fw-semibold">{t.auth.contactPerson} *</label>
                <input
                  type="text"
                  required
                  className="form-control"
                  value={form.contactPerson}
                  onChange={(e) => setForm({ ...form, contactPerson: e.target.value })}
                />
              </div>

              <div className="col-md-4">
                <label className="form-label small fw-semibold">{t.auth.phone} *</label>
                <input
                  type="tel"
                  required
                  pattern="[6-9][0-9]{9}"
                  className="form-control"
                  value={form.mobileNumber}
                  onChange={(e) => setForm({ ...form, mobileNumber: e.target.value })}
                />
              </div>
              <div className="col-md-4">
                <label className="form-label small fw-semibold">{t.auth.email} *</label>
                <input
                  type="email"
                  required
                  className="form-control"
                  value={form.email}
                  onChange={(e) => setForm({ ...form, email: e.target.value })}
                />
              </div>
              <div className="col-md-4">
                <label className="form-label small fw-semibold">{t.auth.password} *</label>
                <input
                  type="password"
                  required
                  minLength={8}
                  className="form-control"
                  value={form.password}
                  onChange={(e) => setForm({ ...form, password: e.target.value })}
                />
              </div>

              <div className="col-12">
                <label className="form-label small fw-semibold">{t.auth.description}</label>
                <textarea
                  rows={3}
                  className="form-control"
                  value={form.description}
                  onChange={(e) => setForm({ ...form, description: e.target.value })}
                  placeholder="Describe your women group's craft specialty, number of artisans, and heritage..."
                />
              </div>

              <div className="col-12 mt-3">
                <button type="submit" disabled={loading} className="btn btn-portal-saffron btn-lg w-100">
                  {loading ? t.common.loading : t.nav.registerShg}
                </button>
              </div>
            </form>

            <div className="text-center small mt-4">
              Already registered? <Link to="/login" className="text-success fw-semibold">{t.nav.login}</Link>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
