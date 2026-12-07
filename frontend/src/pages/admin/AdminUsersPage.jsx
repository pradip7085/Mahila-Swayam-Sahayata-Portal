import { useEffect, useState } from 'react';
import DashboardLayout from '../../layouts/DashboardLayout';
import { adminService } from '../../services/portalService';
import { formatDate } from '../../utils/formatters';
import { adminNavItems } from './AdminDashboardPage';

export default function AdminUsersPage() {
  const [users, setUsers] = useState([]);
  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');

  const loadUsers = () => {
    adminService.getUsers().then(setUsers).catch(() => {});
  };

  useEffect(() => {
    loadUsers();
  }, []);

  const toggleStatus = async (u) => {
    setError('');
    try {
      await adminService.toggleUserActive(u.id, !u.active);
      setMsg(`Updated status for ${u.fullName}`);
      loadUsers();
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to update user status');
    }
  };

  return (
    <DashboardLayout title="User Management" subtitle="Monitor registered customers, SHGs, and platform accounts" navItems={adminNavItems}>
      {msg && <div className="alert alert-success">{msg}</div>}
      {error && <div className="alert alert-danger">{error}</div>}
      <div className="portal-card p-3">
        <div className="table-responsive">
          <table className="table align-middle mb-0">
            <thead>
              <tr className="small text-muted">
                <th>Name</th>
                <th>Email</th>
                <th>Phone</th>
                <th>Role</th>
                <th>Status</th>
                <th>Joined</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {users.map((u) => (
                <tr key={u.id}>
                  <td className="fw-semibold">{u.fullName}</td>
                  <td className="small">{u.email}</td>
                  <td className="small">{u.phone}</td>
                  <td><span className="badge badge-green">{u.role}</span></td>
                  <td>
                    <span className={`badge ${u.active ? 'bg-success' : 'bg-danger'}`}>
                      {u.active ? 'Active' : 'Inactive'}
                    </span>
                  </td>
                  <td className="small">{formatDate(u.createdAt)}</td>
                  <td>
                    {u.role !== 'ADMIN' && (
                      <button
                        className={`btn btn-sm ${u.active ? 'btn-outline-danger' : 'btn-outline-success'}`}
                        onClick={() => toggleStatus(u)}
                      >
                        {u.active ? 'Deactivate' : 'Activate'}
                      </button>
                    )}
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
