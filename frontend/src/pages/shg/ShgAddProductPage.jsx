import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import DashboardLayout from '../../layouts/DashboardLayout';
import { catalogService, shgService } from '../../services/portalService';
import { shgNavItems } from './ShgDashboardPage';

export default function ShgAddProductPage() {
  const navigate = useNavigate();
  const [categories, setCategories] = useState([]);
  const [files, setFiles] = useState(null);
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  const [form, setForm] = useState({
    categoryId: '',
    name: '',
    nameMr: '',
    description: '',
    price: '',
    discountPrice: '',
    stockQuantity: '10',
    unit: 'Piece',
    active: true
  });

  useEffect(() => {
    catalogService.getCategories().then((cats) => {
      setCategories(cats || []);
      if (cats?.length) setForm((f) => ({ ...f, categoryId: String(cats[0].id) }));
    });
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSaving(true);
    try {
      const payload = {
        categoryId: Number(form.categoryId),
        name: form.name,
        nameMr: form.nameMr || null,
        description: form.description,
        price: Number(form.price),
        discountPrice: form.discountPrice ? Number(form.discountPrice) : null,
        stockQuantity: Number(form.stockQuantity),
        unit: form.unit,
        active: true
      };
      const created = await shgService.createProduct(payload);
      if (files && files.length > 0) {
        await shgService.uploadProductImages(created.id, files);
      }
      navigate('/shg/products');
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to create product. Ensure your SHG is verified.');
    } finally {
      setSaving(false);
    }
  };

  return (
    <DashboardLayout title="Add New Product" subtitle="Submit a handmade product for administrator approval" navItems={shgNavItems}>
      {error && <div className="alert alert-danger">{error}</div>}
      <div className="portal-card p-4">
        <form onSubmit={handleSubmit} className="row g-3">
          <div className="col-md-6">
            <label className="form-label small fw-semibold">Category *</label>
            <select className="form-select" required value={form.categoryId} onChange={(e) => setForm({ ...form, categoryId: e.target.value })}>
              {categories.map((c) => (
                <option key={c.id} value={c.id}>{c.nameEn} ({c.nameMr})</option>
              ))}
            </select>
          </div>
          <div className="col-md-6">
            <label className="form-label small fw-semibold">Unit *</label>
            <input type="text" required className="form-control" placeholder="e.g., 500g Pack, Piece, Pair" value={form.unit} onChange={(e) => setForm({ ...form, unit: e.target.value })} />
          </div>
          <div className="col-md-6">
            <label className="form-label small fw-semibold">Product Name (English) *</label>
            <input type="text" required minLength={3} className="form-control" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
          </div>
          <div className="col-md-6">
            <label className="form-label small fw-semibold">Product Name (Marathi - Optional)</label>
            <input type="text" className="form-control" value={form.nameMr} onChange={(e) => setForm({ ...form, nameMr: e.target.value })} />
          </div>
          <div className="col-md-4">
            <label className="form-label small fw-semibold">Price (₹) *</label>
            <input type="number" required min="1" step="0.01" className="form-control" value={form.price} onChange={(e) => setForm({ ...form, price: e.target.value })} />
          </div>
          <div className="col-md-4">
            <label className="form-label small fw-semibold">Discount Price (₹ Optional)</label>
            <input type="number" min="1" step="0.01" className="form-control" value={form.discountPrice} onChange={(e) => setForm({ ...form, discountPrice: e.target.value })} />
          </div>
          <div className="col-md-4">
            <label className="form-label small fw-semibold">Stock Quantity *</label>
            <input type="number" required min="0" className="form-control" value={form.stockQuantity} onChange={(e) => setForm({ ...form, stockQuantity: e.target.value })} />
          </div>
          <div className="col-12">
            <label className="form-label small fw-semibold">Product Description *</label>
            <textarea rows={4} required minLength={10} className="form-control" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
          </div>
          <div className="col-12">
            <label className="form-label small fw-semibold">Upload Product Images (JPG, PNG, WEBP - max 5MB)</label>
            <input type="file" multiple accept=".jpg,.jpeg,.png,.webp" className="form-control" onChange={(e) => setFiles(e.target.files)} />
          </div>
          <div className="col-12">
            <button type="submit" disabled={saving} className="btn btn-portal-primary btn-lg">
              {saving ? 'Submitting...' : 'Submit Product'}
            </button>
          </div>
        </form>
      </div>
    </DashboardLayout>
  );
}
