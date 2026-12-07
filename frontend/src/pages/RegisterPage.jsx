import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useLanguage } from '../context/LanguageContext';

export default function RegisterPage() {
  const { registerCustomer } = useAuth();
  const { t, language } = useLanguage();
  const navigate = useNavigate();

  const [form, setForm] = useState({
    fullName: '',
    email: '',
    phone: '',
    password: '',
    preferredLanguage: language
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      await registerCustomer(form);
      navigate('/customer/dashboard');
    } catch (err) {
      const valErrors = err.response?.data?.data;
      if (valErrors && typeof valErrors === 'object') {
        setError(Object.values(valErrors).join(', '));
      } else {
        setError(err.response?.data?.message || 'Registration failed');
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container py-5">
      <div className="row justify-content-center">
        <div className="col-md-7 col-lg-6">
          <div className="portal-card p-4 p-md-5">
            <h3 className="fw-bold text-success mb-1">{t.auth.registerCustomerTitle}</h3>
            <p className="small text-muted mb-4">
              Create your buyer account to shop directly from rural Mahila Bachat Gats.
            </p>
            {error && <div className="alert alert-danger small">{error}</div>}
            <form onSubmit={handleSubmit} className="d-grid gap-3">
              <div>
                <label className="form-label small fw-semibold">{t.auth.fullName}</label>
                <input
                  type="text"
                  required
                  className="form-control"
                  value={form.fullName}
                  onChange={(e) => setForm({ ...form, fullName: e.target.value })}
                />
              </div>
              <div>
                <label className="form-label small fw-semibold">{t.auth.email}</label>
                <input
                  type="email"
                  required
                  className="form-control"
                  value={form.email}
                  onChange={(e) => setForm({ ...form, email: e.target.value })}
                />
              </div>
              <div>
                <label className="form-label small fw-semibold">{t.auth.phone}</label>
                <input
                  type="tel"
                  required
                  pattern="[6-9][0-9]{9}"
                  className="form-control"
                  placeholder="98XXXXXXXX"
                  value={form.phone}
                  onChange={(e) => setForm({ ...form, phone: e.target.value })}
                />
              </div>
              <div>
                <label className="form-label small fw-semibold">{t.auth.password}</label>
                <input
                  type="password"
                  required
                  minLength={8}
                  className="form-control"
                  value={form.password}
                  onChange={(e) => setForm({ ...form, password: e.target.value })}
                />
              </div>
              <button type="submit" disabled={loading} className="btn btn-portal-primary btn-lg">
                {loading ? t.common.loading : t.nav.register}
              </button>
            </form>
            <hr className="my-4" />
            <div className="text-center small">
              Already registered? <Link to="/login" className="text-success fw-semibold">{t.nav.login}</Link>
              <span className="mx-2">|</span>
              Are you an SHG? <Link to="/register-shg" className="text-warning-emphasis fw-semibold">{t.nav.registerShg}</Link>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
