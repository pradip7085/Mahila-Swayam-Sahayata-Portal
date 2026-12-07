import { useEffect, useState } from 'react';
import { useAuth } from '../../context/AuthContext';
import { useLanguage } from '../../context/LanguageContext';
import DashboardLayout from '../../layouts/DashboardLayout';
import { customerService } from '../../services/portalService';
import { customerNavItems } from './CustomerDashboardPage';

const emptyAddr = {
  recipientName: '',
  phone: '',
  addressLine1: '',
  addressLine2: '',
  villageOrCity: '',
  taluka: '',
  district: '',
  state: 'Maharashtra',
  pincode: '',
  landmark: '',
  defaultAddress: false
};

export default function CustomerProfilePage() {
  const { updateStoredUser } = useAuth();
  const { setLanguage, t } = useLanguage();

  const [profile, setProfile] = useState({ fullName: '', email: '', phone: '', preferredLanguage: 'en' });
  const [addresses, setAddresses] = useState([]);
  const [addrForm, setAddrForm] = useState(emptyAddr);
  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');

  const loadData = () => {
    customerService.getProfile().then(setProfile).catch(() => {});
    customerService.getAddresses().then(setAddresses).catch(() => {});
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleProfileSave = async (e) => {
    e.preventDefault();
    setError('');
    try {
      const updated = await customerService.updateProfile({
        fullName: profile.fullName,
        phone: profile.phone,
        preferredLanguage: profile.preferredLanguage
      });
      setProfile(updated);
      updateStoredUser({ fullName: updated.fullName, phone: updated.phone, preferredLanguage: updated.preferredLanguage });
      setLanguage(updated.preferredLanguage);
      setMsg('Profile updated successfully!');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update profile');
    }
  };

  const handleAddAddress = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await customerService.addAddress(addrForm);
      setAddrForm(emptyAddr);
      setMsg('Delivery address saved!');
      loadData();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to save address');
    }
  };

  const handleDeleteAddress = async (id) => {
    await customerService.deleteAddress(id);
    loadData();
  };

  return (
    <DashboardLayout title={t.nav.myProfile} subtitle="Manage your personal info and saved delivery addresses" navItems={customerNavItems}>
      {msg && <div className="alert alert-success">{msg}</div>}
      {error && <div className="alert alert-danger">{error}</div>}

      <div className="portal-card p-4 mb-4">
        <h5 className="fw-bold mb-3">Personal Information</h5>
        <form onSubmit={handleProfileSave} className="row g-3">
          <div className="col-md-6">
            <label className="form-label small fw-semibold">Full Name</label>
            <input
              type="text"
              required
              className="form-control"
              value={profile.fullName}
              onChange={(e) => setProfile({ ...profile, fullName: e.target.value })}
            />
          </div>
          <div className="col-md-6">
            <label className="form-label small fw-semibold">Email</label>
            <input type="email" className="form-control" value={profile.email} disabled />
          </div>
          <div className="col-md-6">
            <label className="form-label small fw-semibold">Mobile Number</label>
            <input
              type="tel"
              required
              pattern="[6-9][0-9]{9}"
              className="form-control"
              value={profile.phone}
              onChange={(e) => setProfile({ ...profile, phone: e.target.value })}
            />
          </div>
          <div className="col-md-6">
            <label className="form-label small fw-semibold">Preferred Language</label>
            <select
              className="form-select"
              value={profile.preferredLanguage}
              onChange={(e) => setProfile({ ...profile, preferredLanguage: e.target.value })}
            >
              <option value="en">English</option>
              <option value="mr">मराठी (Marathi)</option>
            </select>
          </div>
          <div className="col-12">
            <button type="submit" className="btn btn-portal-primary">{t.common.save}</button>
          </div>
        </form>
      </div>

      <div className="portal-card p-4 mb-4">
        <h5 className="fw-bold mb-3">Saved Delivery Addresses</h5>
        <div className="row g-3 mb-4">
          {addresses.map((a) => (
            <div key={a.id} className="col-md-6">
              <div className="border rounded-4 p-3 h-100 d-flex flex-column justify-content-between">
                <div>
                  <div className="d-flex justify-content-between">
                    <strong>{a.recipientName}</strong>
                    {a.defaultAddress && <span className="badge badge-green">Default</span>}
                  </div>
                  <div className="small text-muted">{a.phone}</div>
                  <p className="small mb-0 mt-1">{a.formattedAddress}</p>
                </div>
                <button
                  type="button"
                  onClick={() => handleDeleteAddress(a.id)}
                  className="btn btn-outline-danger btn-sm mt-2 align-self-start"
                >
                  Delete
                </button>
              </div>
            </div>
          ))}
        </div>

        <h6 className="fw-bold mb-2">Add New Address</h6>
        <form onSubmit={handleAddAddress} className="row g-2">
          <div className="col-md-6">
            <input type="text" required className="form-control" placeholder="Recipient Name" value={addrForm.recipientName} onChange={(e) => setAddrForm({ ...addrForm, recipientName: e.target.value })} />
          </div>
          <div className="col-md-6">
            <input type="tel" required pattern="[6-9][0-9]{9}" className="form-control" placeholder="10-digit Mobile" value={addrForm.phone} onChange={(e) => setAddrForm({ ...addrForm, phone: e.target.value })} />
          </div>
          <div className="col-12">
            <input type="text" required className="form-control" placeholder="House / Street / Locality" value={addrForm.addressLine1} onChange={(e) => setAddrForm({ ...addrForm, addressLine1: e.target.value })} />
          </div>
          <div className="col-md-4">
            <input type="text" required className="form-control" placeholder="Village / City" value={addrForm.villageOrCity} onChange={(e) => setAddrForm({ ...addrForm, villageOrCity: e.target.value })} />
          </div>
          <div className="col-md-4">
            <input type="text" required className="form-control" placeholder="District" value={addrForm.district} onChange={(e) => setAddrForm({ ...addrForm, district: e.target.value })} />
          </div>
          <div className="col-md-4">
            <input type="text" required pattern="\d{6}" className="form-control" placeholder="Pincode" value={addrForm.pincode} onChange={(e) => setAddrForm({ ...addrForm, pincode: e.target.value })} />
          </div>
          <div className="col-12">
            <button type="submit" className="btn btn-portal-saffron btn-sm mt-2">Save Address</button>
          </div>
        </form>
      </div>
    </DashboardLayout>
  );
}
