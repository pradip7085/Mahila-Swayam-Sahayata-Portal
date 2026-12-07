import { useEffect, useState } from 'react';
import StatusBadge from '../../components/StatusBadge';
import DashboardLayout from '../../layouts/DashboardLayout';
import { adminService } from '../../services/portalService';
import { adminNavItems } from './AdminDashboardPage';

export default function AdminShgsPage() {
  const [shgs, setShgs] = useState([]);
  const [filter, setFilter] = useState('');
  const [msg, setMsg] = useState('');

  const loadShgs = (status = filter) => {
    adminService.getShgs(status).then(setShgs).catch(() => {});
  };

  useEffect(() => {
    loadShgs();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [filter]);

  const handleApprove = async (id) => {
    await adminService.approveShg(id);
    setMsg('SHG verified and approved!');
    loadShgs();
  };

  const handleReject = async (id) => {
    const reason = window.prompt('Enter rejection reason:', 'Incomplete documentation');
    if (!reason) return;
    await adminService.rejectShg(id, reason);
    setMsg('SHG rejected.');
    loadShgs();
  };

  const handleSuspend = async (id) => {
    const reason = window.prompt('Enter suspension reason:', 'Policy compliance review');
    if (!reason) return;
    await adminService.suspendShg(id, reason);
    setMsg('SHG suspended.');
    loadShgs();
  };

  return (
    <DashboardLayout title="SHG Verification & Management" subtitle="Approve, reject, or suspend Self-Help Group accounts" navItems={adminNavItems}>
      {msg && <div className="alert alert-success">{msg}</div>}

      <div className="d-flex gap-2 mb-3 flex-wrap">
        {['', 'PENDING', 'VERIFIED', 'REJECTED', 'SUSPENDED'].map((st) => (
          <button
            key={st || 'ALL'}
            className={`btn btn-sm ${filter === st ? 'btn-portal-primary' : 'btn-outline-secondary'}`}
            onClick={() => setFilter(st)}
          >
            {st || 'All SHGs'}
          </button>
        ))}
      </div>

      <div className="d-grid gap-3">
        {shgs.map((g) => (
          <div key={g.id} className="portal-card p-4">
            <div className="d-flex flex-wrap justify-content-between align-items-start gap-2">
              <div>
                <h5 className="fw-bold text-success mb-1">{g.groupName}</h5>
                <div className="small text-muted">
                  {g.village}, Taluka {g.taluka}, Dist. {g.district} ({g.pincode}) • Contact: {g.contactPerson} ({g.mobileNumber})
                </div>
                {g.registrationNumber && <div className="small">Reg #: {g.registrationNumber}</div>}
                {g.rejectionReason && <div className="small text-danger mt-1">Reason: {g.rejectionReason}</div>}
              </div>
              <StatusBadge status={g.verificationStatus} />
            </div>
            <p className="small text-secondary my-2">{g.description}</p>
            <div className="d-flex gap-2 justify-content-end">
              {g.verificationStatus !== 'VERIFIED' && (
                <button className="btn btn-sm btn-portal-primary" onClick={() => handleApprove(g.id)}>
                  Approve
                </button>
              )}
              {g.verificationStatus === 'PENDING' && (
                <button className="btn btn-sm btn-outline-danger" onClick={() => handleReject(g.id)}>
                  Reject
                </button>
              )}
              {g.verificationStatus === 'VERIFIED' && (
                <button className="btn btn-sm btn-outline-warning" onClick={() => handleSuspend(g.id)}>
                  Suspend
                </button>
              )}
            </div>
          </div>
        ))}
      </div>
    </DashboardLayout>
  );
}
