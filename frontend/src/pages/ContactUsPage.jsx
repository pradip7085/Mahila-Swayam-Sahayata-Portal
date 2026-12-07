import { useState } from 'react';
import { useLanguage } from '../context/LanguageContext';

export default function ContactUsPage() {
  const { t } = useLanguage();
  const [form, setForm] = useState({ name: '', email: '', subject: '', message: '' });
  const [submitted, setSubmitted] = useState(false);

  const handleSubmit = (e) => {
    e.preventDefault();
    setSubmitted(true);
    setForm({ name: '', email: '', subject: '', message: '' });
  };

  return (
    <div className="container py-5">
      <div className="row g-4">
        <div className="col-lg-5">
          <h2 className="fw-bold text-success mb-3">{t.nav.contact}</h2>
          <p className="text-muted mb-4">
            Have questions about SHG onboarding, product quality verification, or customer orders? Reach out to our Maharashtra support team.
          </p>
          <div className="portal-card p-4 d-grid gap-3">
            <div>
              <h6 className="fw-bold mb-1"><i className="bi bi-building text-success me-2" />State Coordination Office</h6>
              <p className="small text-muted mb-0">Gramin Udyog Bhavan, Shivajinagar, Pune - 411005, Maharashtra</p>
            </div>
            <div>
              <h6 className="fw-bold mb-1"><i className="bi bi-telephone text-success me-2" />Helpline (Mon–Sat, 9 AM – 6 PM)</h6>
              <p className="small text-muted mb-0">+91 20 2450 8800</p>
            </div>
            <div>
              <h6 className="fw-bold mb-1"><i className="bi bi-envelope text-success me-2" />Email</h6>
              <p className="small text-muted mb-0">support@mahilaportal.in</p>
            </div>
          </div>
        </div>

        <div className="col-lg-7">
          <div className="portal-card p-4">
            <h4 className="fw-bold mb-3">Send Us a Message</h4>
            {submitted && (
              <div className="alert alert-success">
                Thank you for contacting Mahila Swayam Sahayata Portal! Our team will respond within 24 hours.
              </div>
            )}
            <form onSubmit={handleSubmit} className="d-grid gap-3">
              <div className="row g-3">
                <div className="col-md-6">
                  <label className="form-label small fw-semibold">Your Name</label>
                  <input
                    type="text"
                    required
                    className="form-control"
                    value={form.name}
                    onChange={(e) => setForm({ ...form, name: e.target.value })}
                  />
                </div>
                <div className="col-md-6">
                  <label className="form-label small fw-semibold">Email</label>
                  <input
                    type="email"
                    required
                    className="form-control"
                    value={form.email}
                    onChange={(e) => setForm({ ...form, email: e.target.value })}
                  />
                </div>
              </div>
              <div>
                <label className="form-label small fw-semibold">Subject</label>
                <input
                  type="text"
                  required
                  className="form-control"
                  value={form.subject}
                  onChange={(e) => setForm({ ...form, subject: e.target.value })}
                />
              </div>
              <div>
                <label className="form-label small fw-semibold">Message</label>
                <textarea
                  rows={4}
                  required
                  className="form-control"
                  value={form.message}
                  onChange={(e) => setForm({ ...form, message: e.target.value })}
                />
              </div>
              <button type="submit" className="btn btn-portal-primary">Send Message</button>
            </form>
          </div>
        </div>
      </div>
    </div>
  );
}
