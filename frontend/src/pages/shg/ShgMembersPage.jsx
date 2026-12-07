import { useEffect, useState } from 'react';
import DashboardLayout from '../../layouts/DashboardLayout';
import { shgService } from '../../services/portalService';
import { shgNavItems } from './ShgDashboardPage';

const emptyMember = {
  fullName: '',
  roleInGroup: 'Member',
  phone: '',
  age: '',
  aadhaarLastFour: '',
  skillArea: '',
  active: true
};

export default function ShgMembersPage() {
  const [members, setMembers] = useState([]);
  const [form, setForm] = useState(emptyMember);
  const [editingId, setEditingId] = useState(null);
  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');

  const loadMembers = () => {
    shgService.getMembers().then(setMembers).catch(() => {});
  };

  useEffect(() => {
    loadMembers();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setMsg('');
    const payload = {
      ...form,
      age: form.age ? Number(form.age) : null
    };
    try {
      if (editingId) {
        await shgService.updateMember(editingId, payload);
        setMsg('Member updated!');
      } else {
        await shgService.addMember(payload);
        setMsg('Member added!');
      }
      setForm(emptyMember);
      setEditingId(null);
      loadMembers();
    } catch (err) {
      setError(err.response?.data?.message || 'Operation failed');
    }
  };

  const startEdit = (m) => {
    setEditingId(m.id);
    setForm({
      fullName: m.fullName,
      roleInGroup: m.roleInGroup,
      phone: m.phone || '',
      age: m.age || '',
      aadhaarLastFour: m.aadhaarLastFour || '',
      skillArea: m.skillArea || '',
      active: m.active
    });
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Remove this member from the group?')) return;
    await shgService.removeMember(id);
    loadMembers();
  };

  return (
    <DashboardLayout title="Manage Group Members" subtitle="Add, update, or remove Mahila Bachat Gat members" navItems={shgNavItems}>
      {msg && <div className="alert alert-success">{msg}</div>}
      {error && <div className="alert alert-danger">{error}</div>}

      <div className="portal-card p-4 mb-4">
        <h5 className="fw-bold mb-3">{editingId ? 'Edit Member' : 'Add New Member'}</h5>
        <form onSubmit={handleSubmit} className="row g-3">
          <div className="col-md-4">
            <input type="text" required className="form-control" placeholder="Full Name *" value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} />
          </div>
          <div className="col-md-4">
            <input type="text" required className="form-control" placeholder="Role (e.g., President, Member) *" value={form.roleInGroup} onChange={(e) => setForm({ ...form, roleInGroup: e.target.value })} />
          </div>
          <div className="col-md-4">
            <input type="tel" pattern="^$|^[6-9][0-9]{9}$" className="form-control" placeholder="Mobile (10 digits)" value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} />
          </div>
          <div className="col-md-3">
            <input type="number" min="18" max="100" className="form-control" placeholder="Age" value={form.age} onChange={(e) => setForm({ ...form, age: e.target.value })} />
          </div>
          <div className="col-md-3">
            <input type="text" pattern="^$|^\d{4}$" className="form-control" placeholder="Aadhaar Last 4" value={form.aadhaarLastFour} onChange={(e) => setForm({ ...form, aadhaarLastFour: e.target.value })} />
          </div>
          <div className="col-md-6">
            <input type="text" className="form-control" placeholder="Skill Area (e.g., Bamboo Craft, Masala)" value={form.skillArea} onChange={(e) => setForm({ ...form, skillArea: e.target.value })} />
          </div>
          <div className="col-12 d-flex gap-2">
            <button type="submit" className="btn btn-portal-primary">{editingId ? 'Update Member' : 'Add Member'}</button>
            {editingId && (
              <button type="button" className="btn btn-outline-secondary" onClick={() => { setEditingId(null); setForm(emptyMember); }}>
                Cancel
              </button>
            )}
          </div>
        </form>
      </div>

      <div className="portal-card p-4">
        <h5 className="fw-bold mb-3">Members List ({members.length})</h5>
        <div className="table-responsive">
          <table className="table align-middle mb-0">
            <thead>
              <tr className="small text-muted">
                <th>Name</th>
                <th>Role</th>
                <th>Phone</th>
                <th>Skill</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {members.map((m) => (
                <tr key={m.id}>
                  <td className="fw-semibold">{m.fullName}</td>
                  <td>{m.roleInGroup}</td>
                  <td className="small">{m.phone || '-'}</td>
                  <td className="small">{m.skillArea || '-'}</td>
                  <td>
                    <div className="d-flex gap-2">
                      <button className="btn btn-sm btn-outline-success" onClick={() => startEdit(m)}>Edit</button>
                      <button className="btn btn-sm btn-outline-danger" onClick={() => handleDelete(m.id)}>Remove</button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </DashboardLayout>
  );
}
