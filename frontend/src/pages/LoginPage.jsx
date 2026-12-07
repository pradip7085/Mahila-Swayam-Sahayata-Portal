import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useLanguage } from '../context/LanguageContext';
import { authService } from '../services/portalService';

export default function LoginPage() {
  const { login } = useAuth();
  const { t } = useLanguage();
  const navigate = useNavigate();

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const [mode, setMode] = useState('login'); // 'login' | 'forgot' | 'reset'
  const [resetEmail, setResetEmail] = useState('');
  const [resetToken, setResetToken] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [infoMsg, setInfoMsg] = useState('');

  const handleLogin = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const user = await login({ email, password });
      if (user.role === 'ADMIN') navigate('/admin/dashboard');
      else if (user.role === 'SHG') navigate('/shg/dashboard');
      else navigate('/customer/dashboard');
    } catch (err) {
      setError(err.response?.data?.message || 'Invalid email or password');
    } finally {
      setLoading(false);
    }
  };

  const handleForgot = async (e) => {
    e.preventDefault();
    setError('');
    setInfoMsg('');
    try {
      const res = await authService.forgotPassword(resetEmail);
      const tokenPreview = res?.data?.resetToken;
      if (tokenPreview) {
        setResetToken(tokenPreview);
      }
      setInfoMsg(res.message);
      setMode('reset');
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to process request');
    }
  };

  const handleReset = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await authService.resetPassword({ token: resetToken, newPassword });
      setInfoMsg('Password reset successfully! You can now sign in.');
      setMode('login');
    } catch (err) {
      setError(err.response?.data?.message || 'Invalid or expired token');
    }
  };

  return (
    <div className="container py-5">
      <div className="row justify-content-center">
        <div className="col-md-6 col-lg-5">
          <div className="portal-card p-4 p-md-5">
            <h3 className="fw-bold text-success mb-1">
              {mode === 'login' ? t.auth.loginTitle : t.auth.resetPasswordTitle}
            </h3>
            <p className="small text-muted mb-4">{t.auth.loginSubtitle}</p>

            {error && <div className="alert alert-danger small">{error}</div>}
            {infoMsg && <div className="alert alert-success small">{infoMsg}</div>}

            {mode === 'login' && (
              <form onSubmit={handleLogin} className="d-grid gap-3">
                <div>
                  <label className="form-label small fw-semibold">{t.auth.email}</label>
                  <input
                    type="email"
                    required
                    className="form-control"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    placeholder="name@example.com"
                  />
                </div>
                <div>
                  <label className="form-label small fw-semibold">{t.auth.password}</label>
                  <input
                    type="password"
                    required
                    className="form-control"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    placeholder="••••••••"
                  />
                </div>
                <div className="d-flex justify-content-end">
                  <button
                    type="button"
                    className="btn btn-link btn-sm p-0 text-decoration-none"
                    onClick={() => {
                      setMode('forgot');
                      setError('');
                    }}
                  >
                    {t.auth.forgotPassword}
                  </button>
                </div>
                <button type="submit" disabled={loading} className="btn btn-portal-primary btn-lg">
                  {loading ? t.common.loading : t.nav.login}
                </button>
              </form>
            )}

            {mode === 'forgot' && (
              <form onSubmit={handleForgot} className="d-grid gap-3">
                <div>
                  <label className="form-label small fw-semibold">{t.auth.email}</label>
                  <input
                    type="email"
                    required
                    className="form-control"
                    value={resetEmail}
                    onChange={(e) => setResetEmail(e.target.value)}
                  />
                </div>
                <button type="submit" className="btn btn-portal-saffron">Request Reset Token</button>
                <button type="button" className="btn btn-link btn-sm" onClick={() => setMode('login')}>
                  Back to Login
                </button>
              </form>
            )}

            {mode === 'reset' && (
              <form onSubmit={handleReset} className="d-grid gap-3">
                <div>
                  <label className="form-label small fw-semibold">Reset Token</label>
                  <input
                    type="text"
                    required
                    className="form-control"
                    value={resetToken}
                    onChange={(e) => setResetToken(e.target.value)}
                  />
                </div>
                <div>
                  <label className="form-label small fw-semibold">New Password (min 8 chars)</label>
                  <input
                    type="password"
                    required
                    minLength={8}
                    className="form-control"
                    value={newPassword}
                    onChange={(e) => setNewPassword(e.target.value)}
                  />
                </div>
                <button type="submit" className="btn btn-portal-primary">Reset Password</button>
                <button type="button" className="btn btn-link btn-sm" onClick={() => setMode('login')}>
                  Back to Login
                </button>
              </form>
            )}

            <hr className="my-4" />
            <div className="text-center small">
              <span className="text-muted">{t.auth.noAccount} </span>
              <Link to="/register" className="fw-semibold text-success text-decoration-none">
                {t.nav.register}
              </Link>
              <span className="mx-2 text-muted">|</span>
              <Link to="/register-shg" className="fw-semibold text-warning-emphasis text-decoration-none">
                {t.nav.registerShg}
              </Link>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
