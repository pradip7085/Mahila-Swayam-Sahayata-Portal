import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import StatusBadge from '../../components/StatusBadge';
import DashboardLayout from '../../layouts/DashboardLayout';
import { catalogService, shgService } from '../../services/portalService';
import { formatCurrency, resolveImageUrl } from '../../utils/formatters';
import { shgNavItems } from './ShgDashboardPage';

export default function ShgProductsPage() {
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [editing, setEditing] = useState(null);
  const [msg, setMsg] = useState('');
  const [error, setError] = useState('');

  const loadData = () => {
    shgService.getProducts().then(setProducts).catch(() => {});
  };

  useEffect(() => {
    loadData();
    catalogService.getCategories().then(setCategories).catch(() => {});
  }, []);

  const handleUpdate = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await shgService.updateProduct(editing.id, {
        categoryId: Number(editing.categoryId),
        name: editing.name,
        nameMr: editing.nameMr || null,
        description: editing.description,
        price: Number(editing.price),
        discountPrice: editing.discountPrice ? Number(editing.discountPrice) : null,
        stockQuantity: Number(editing.stockQuantity),
        unit: editing.unit,
        active: editing.active
      });
      setEditing(null);
      setMsg('Product updated!');
      loadData();
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to update product');
    }
  };

  const handleDeactivate = async (id) => {
    if (!window.confirm('Deactivate this product?')) return;
    await shgService.deleteProduct(id);
    loadData();
  };

  return (
    <DashboardLayout title="Manage Products" subtitle="Edit pricing, update inventory, and check approval status" navItems={shgNavItems}>
      {msg && <div className="alert alert-success">{msg}</div>}
      {error && <div className="alert alert-danger">{error}</div>}

      <div className="d-flex justify-content-end mb-3">
        <Link to="/shg/add-product" className="btn btn-portal-primary btn-sm">
          <i className="bi bi-plus-lg me-1" /> Add Product
        </Link>
      </div>

      {editing && (
        <div className="portal-card p-4 mb-4 border-success">
          <h5 className="fw-bold mb-3">Edit: {editing.name}</h5>
          <form onSubmit={handleUpdate} className="row g-3">
            <div className="col-md-6">
              <label className="form-label small fw-semibold">Name</label>
              <input type="text" required className="form-control" value={editing.name} onChange={(e) => setEditing({ ...editing, name: e.target.value })} />
            </div>
            <div className="col-md-6">
              <label className="form-label small fw-semibold">Category</label>
              <select className="form-select" value={editing.categoryId} onChange={(e) => setEditing({ ...editing, categoryId: e.target.value })}>
                {categories.map((c) => <option key={c.id} value={c.id}>{c.nameEn}</option>)}
              </select>
            </div>
            <div className="col-md-4">
              <label className="form-label small fw-semibold">Price (₹)</label>
              <input type="number" required min="1" step="0.01" className="form-control" value={editing.price} onChange={(e) => setEditing({ ...editing, price: e.target.value })} />
            </div>
            <div className="col-md-4">
              <label className="form-label small fw-semibold">Discount Price (₹)</label>
              <input type="number" min="1" step="0.01" className="form-control" value={editing.discountPrice || ''} onChange={(e) => setEditing({ ...editing, discountPrice: e.target.value })} />
            </div>
            <div className="col-md-4">
              <label className="form-label small fw-semibold">Stock</label>
              <input type="number" required min="0" className="form-control" value={editing.stockQuantity} onChange={(e) => setEditing({ ...editing, stockQuantity: e.target.value })} />
            </div>
            <div className="col-12">
              <label className="form-label small fw-semibold">Description</label>
              <textarea rows={2} required className="form-control" value={editing.description} onChange={(e) => setEditing({ ...editing, description: e.target.value })} />
            </div>
            <div className="col-12 d-flex gap-2">
              <button type="submit" className="btn btn-portal-primary btn-sm">Save</button>
              <button type="button" className="btn btn-outline-secondary btn-sm" onClick={() => setEditing(null)}>Cancel</button>
            </div>
          </form>
        </div>
      )}

      <div className="portal-card p-3">
        <div className="table-responsive">
          <table className="table align-middle mb-0">
            <thead>
              <tr className="small text-muted">
                <th>Product</th>
                <th>Price</th>
                <th>Stock</th>
                <th>Approval</th>
                <th>Active</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {products.map((p) => (
                <tr key={p.id}>
                  <td>
                    <div className="d-flex align-items-center gap-2">
                      <img src={resolveImageUrl(p.images?.[0]?.imageUrl)} alt="" className="rounded" style={{ width: 42, height: 42, objectFit: 'cover' }} />
                      <div>
                        <div className="fw-semibold small">{p.name}</div>
                        {p.rejectionReason && <small className="text-danger">{p.rejectionReason}</small>}
                      </div>
                    </div>
                  </td>
                  <td className="small fw-semibold">{formatCurrency(p.effectivePrice)}</td>
                  <td className="small">{p.stockQuantity} {p.unit}</td>
                  <td><StatusBadge status={p.approvalStatus} /></td>
                  <td><span className={`badge ${p.active ? 'bg-success' : 'bg-secondary'}`}>{p.active ? 'Active' : 'Inactive'}</span></td>
                  <td>
                    <div className="d-flex gap-2">
                      <button className="btn btn-sm btn-outline-success" onClick={() => setEditing(p)}>Edit</button>
                      {p.active && (
                        <button className="btn btn-sm btn-outline-danger" onClick={() => handleDeactivate(p.id)}>Delete</button>
                      )}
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
