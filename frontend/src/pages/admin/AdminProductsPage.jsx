import { useEffect, useState } from 'react';
import StatusBadge from '../../components/StatusBadge';
import DashboardLayout from '../../layouts/DashboardLayout';
import { adminService } from '../../services/portalService';
import { formatCurrency, resolveImageUrl } from '../../utils/formatters';
import { adminNavItems } from './AdminDashboardPage';

export default function AdminProductsPage() {
  const [products, setProducts] = useState([]);
  const [filter, setFilter] = useState('PENDING');
  const [msg, setMsg] = useState('');

  const loadProducts = (st = filter) => {
    adminService.getProducts(st).then(setProducts).catch(() => {});
  };

  useEffect(() => {
    loadProducts();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [filter]);

  const handleApprove = async (id) => {
    await adminService.approveProduct(id);
    setMsg('Product approved and published!');
    loadProducts();
  };

  const handleReject = async (id) => {
    const reason = window.prompt('Enter rejection reason:', 'Please improve product description and pricing clarity');
    if (!reason) return;
    await adminService.rejectProduct(id, reason);
    setMsg('Product rejected.');
    loadProducts();
  };

  return (
    <DashboardLayout title="Product Approval" subtitle="Review SHG products before publishing on the marketplace" navItems={adminNavItems}>
      {msg && <div className="alert alert-success">{msg}</div>}

      <div className="d-flex gap-2 mb-3">
        {['PENDING', 'APPROVED', 'REJECTED', ''].map((st) => (
          <button
            key={st || 'ALL'}
            className={`btn btn-sm ${filter === st ? 'btn-portal-primary' : 'btn-outline-secondary'}`}
            onClick={() => setFilter(st)}
          >
            {st || 'All Products'}
          </button>
        ))}
      </div>

      <div className="portal-card p-3">
        <div className="table-responsive">
          <table className="table align-middle mb-0">
            <thead>
              <tr className="small text-muted">
                <th>Product</th>
                <th>SHG</th>
                <th>Category</th>
                <th>Price</th>
                <th>Status</th>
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
                        <small className="text-muted">Stock: {p.stockQuantity}</small>
                      </div>
                    </div>
                  </td>
                  <td className="small">{p.shgGroupName}</td>
                  <td className="small">{p.categoryNameEn}</td>
                  <td className="small fw-semibold">{formatCurrency(p.effectivePrice)}</td>
                  <td><StatusBadge status={p.approvalStatus} /></td>
                  <td>
                    <div className="d-flex gap-2">
                      {p.approvalStatus !== 'APPROVED' && (
                        <button className="btn btn-sm btn-portal-primary" onClick={() => handleApprove(p.id)}>Approve</button>
                      )}
                      {p.approvalStatus === 'PENDING' && (
                        <button className="btn btn-sm btn-outline-danger" onClick={() => handleReject(p.id)}>Reject</button>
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
