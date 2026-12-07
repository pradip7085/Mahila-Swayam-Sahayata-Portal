import { useEffect, useState } from 'react';
import DashboardLayout from '../../layouts/DashboardLayout';
import { adminService } from '../../services/portalService';
import { adminNavItems } from './AdminDashboardPage';

export default function AdminCategoriesPage() {
  const [categories, setCategories] = useState([]);
  const [form, setForm] = useState({ nameEn: '', nameMr: '', description: '', iconName: 'bi-tag', active: true });
  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');

  const loadCategories = () => {
    adminService.getCategories().then(setCategories).catch(() => {});
  };

  useEffect(() => {
    loadCategories();
  }, []);

  const handleCreate = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await adminService.createCategory(form);
      setForm({ nameEn: '', nameMr: '', description: '', iconName: 'bi-tag', active: true });
      setMsg('Category created!');
      loadCategories();
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to create category');
    }
  };

  const toggleActive = async (c) => {
    await adminService.updateCategory(c.id, {
      nameEn: c.nameEn,
      nameMr: c.nameMr,
      description: c.description,
      iconName: c.iconName,
      active: !c.active
    });
    loadCategories();
  };

  return (
    <DashboardLayout title="Category Management" subtitle="Manage English and Marathi product categories" navItems={adminNavItems}>
      {msg && <div className="alert alert-success">{msg}</div>}
      {error && <div className="alert alert-danger">{error}</div>}

      <div className="portal-card p-4 mb-4">
        <h5 className="fw-bold mb-3">Add New Category</h5>
        <form onSubmit={handleCreate} className="row g-3">
          <div className="col-md-4">
            <input type="text" required className="form-control" placeholder="English Name *" value={form.nameEn} onChange={(e) => setForm({ ...form, nameEn: e.target.value })} />
          </div>
          <div className="col-md-4">
            <input type="text" required className="form-control" placeholder="Marathi Name *" value={form.nameMr} onChange={(e) => setForm({ ...form, nameMr: e.target.value })} />
          </div>
          <div className="col-md-4">
            <input type="text" className="form-control" placeholder="Bootstrap Icon (e.g., bi-tag)" value={form.iconName} onChange={(e) => setForm({ ...form, iconName: e.target.value })} />
          </div>
          <div className="col-12">
            <input type="text" className="form-control" placeholder="Description" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
          </div>
          <div className="col-12">
            <button type="submit" className="btn btn-portal-primary btn-sm">Add Category</button>
          </div>
        </form>
      </div>

      <div className="portal-card p-3">
        <table className="table align-middle mb-0">
          <thead>
            <tr className="small text-muted">
              <th>English</th>
              <th>Marathi</th>
              <th>Slug</th>
              <th>Status</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            {categories.map((c) => (
              <tr key={c.id}>
                <td className="fw-semibold">{c.nameEn}</td>
                <td>{c.nameMr}</td>
                <td className="small text-muted">{c.slug}</td>
                <td><span className={`badge ${c.active ? 'bg-success' : 'bg-secondary'}`}>{c.active ? 'Active' : 'Hidden'}</span></td>
                <td>
                  <button className="btn btn-sm btn-outline-secondary" onClick={() => toggleActive(c)}>
                    {c.active ? 'Disable' : 'Enable'}
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </DashboardLayout>
  );
}
