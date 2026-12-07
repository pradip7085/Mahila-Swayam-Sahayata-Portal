import { useEffect, useState } from 'react';
import StatusBadge from '../../components/StatusBadge';
import DashboardLayout from '../../layouts/DashboardLayout';
import { shgService } from '../../services/portalService';
import { shgNavItems } from './ShgDashboardPage';

export default function ShgProfilePage() {
  const [profile, setProfile] = useState(null);
  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    shgService.getProfile().then(setProfile).catch(() => {});
  }, []);

  const handleSave = async (e) => {
    e.preventDefault();
    setError('');
    setMsg('');
    try {
      const updated = await shgService.updateProfile({
        groupName: profile.groupName,
        registrationNumber: profile.registrationNumber,
        village: profile.village,
        taluka: profile.taluka,
        district: profile.district,
        state: profile.state,
        pincode: profile.pincode,
        contactPerson: profile.contactPerson,
        mobileNumber: profile.mobileNumber,
        description: profile.description,
        logoUrl: profile.logoUrl,
        documentUrl: profile.documentUrl
      });
      setProfile(updated);
      setMsg('SHG group profile updated!');
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to update profile');
    }
  };

  const handleFileUpload = async (e, field) => {
    const file = e.target.files?.[0];
    if (!file) return;
    try {
      const res = await shgService.uploadAsset(file, field === 'documentUrl' ? 'document' : 'logo');
      setProfile((prev) => ({ ...prev, [field]: res.url }));
      setMsg('File uploaded. Click Save Changes to persist.');
    } catch (err) {
      setError(err.response?.data?.message || 'File upload failed');
    }
  };

  if (!profile) return <DashboardLayout title="Group Profile" navItems={shgNavItems}>Loading...</DashboardLayout>;

  return (
    <DashboardLayout title="Group Profile" subtitle="Manage your Mahila Bachat Gat details and documents" navItems={shgNavItems}>
      {msg && <div className="alert alert-success">{msg}</div>}
      {error && <div className="alert alert-danger">{error}</div>}

      <div className="portal-card p-4">
        <div className="d-flex justify-content-between align-items-center mb-3">
          <h5 className="fw-bold mb-0">{profile.groupName}</h5>
          <StatusBadge status={profile.verificationStatus} />
        </div>
        <form onSubmit={handleSave} className="row g-3">
          <div className="col-md-8">
            <label className="form-label small fw-semibold">Group Name</label>
            <input type="text" required className="form-control" value={profile.groupName} onChange={(e) => setProfile({ ...profile, groupName: e.target.value })} />
          </div>
          <div className="col-md-4">
            <label className="form-label small fw-semibold">Registration Number</label>
            <input type="text" className="form-control" value={profile.registrationNumber || ''} onChange={(e) => setProfile({ ...profile, registrationNumber: e.target.value })} />
          </div>
          <div className="col-md-4">
            <label className="form-label small fw-semibold">Village</label>
            <input type="text" required className="form-control" value={profile.village} onChange={(e) => setProfile({ ...profile, village: e.target.value })} />
          </div>
          <div className="col-md-4">
            <label className="form-label small fw-semibold">Taluka</label>
            <input type="text" required className="form-control" value={profile.taluka} onChange={(e) => setProfile({ ...profile, taluka: e.target.value })} />
          </div>
          <div className="col-md-4">
            <label className="form-label small fw-semibold">District</label>
            <input type="text" required className="form-control" value={profile.district} onChange={(e) => setProfile({ ...profile, district: e.target.value })} />
          </div>
          <div className="col-md-4">
            <label className="form-label small fw-semibold">State</label>
            <input type="text" required className="form-control" value={profile.state} onChange={(e) => setProfile({ ...profile, state: e.target.value })} />
          </div>
          <div className="col-md-4">
            <label className="form-label small fw-semibold">Pincode</label>
            <input type="text" required pattern="\d{6}" className="form-control" value={profile.pincode} onChange={(e) => setProfile({ ...profile, pincode: e.target.value })} />
          </div>
          <div className="col-md-4">
            <label className="form-label small fw-semibold">Contact Person</label>
            <input type="text" required className="form-control" value={profile.contactPerson} onChange={(e) => setProfile({ ...profile, contactPerson: e.target.value })} />
          </div>
          <div className="col-md-6">
            <label className="form-label small fw-semibold">Mobile Number</label>
            <input type="tel" required pattern="[6-9][0-9]{9}" className="form-control" value={profile.mobileNumber} onChange={(e) => setProfile({ ...profile, mobileNumber: e.target.value })} />
          </div>
          <div className="col-md-6">
            <label className="form-label small fw-semibold">Group Logo / Photo</label>
            <input type="file" accept=".jpg,.jpeg,.png,.webp" className="form-control" onChange={(e) => handleFileUpload(e, 'logoUrl')} />
          </div>
          <div className="col-12">
            <label className="form-label small fw-semibold">Description</label>
            <textarea rows={3} className="form-control" value={profile.description || ''} onChange={(e) => setProfile({ ...profile, description: e.target.value })} />
          </div>
          <div className="col-12">
            <button type="submit" className="btn btn-portal-primary">Save Changes</button>
          </div>
        </form>
      </div>
    </DashboardLayout>
  );
}
