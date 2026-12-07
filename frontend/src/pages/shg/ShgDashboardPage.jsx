import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import StatusBadge from '../../components/StatusBadge';
import { useLanguage } from '../../context/LanguageContext';
import DashboardLayout from '../../layouts/DashboardLayout';
import { shgService } from '../../services/portalService';
import { formatCurrency } from '../../utils/formatters';

export const shgNavItems = [
  { to: '/shg/dashboard', label: 'SHG Dashboard', icon: 'bi-speedometer2' },
  { to: '/shg/profile', label: 'Group Profile', icon: 'bi-building' },
  { to: '/shg/members', label: 'Manage Members', icon: 'bi-people' },
  { to: '/shg/add-product', label: 'Add Product', icon: 'bi-plus-circle' },
  { to: '/shg/products', label: 'Manage Products', icon: 'bi-box-seam' },
  { to: '/shg/orders', label: 'Manage Orders', icon: 'bi-truck' },
  { to: '/shg/reports', label: 'Sales Reports', icon: 'bi-bar-chart-line' }
];

export default function ShgDashboardPage() {
  const { t } = useLanguage();
  const [dashboard, setDashboard] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    shgService
      .getDashboard()
      .then(setDashboard)
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  return (
    <DashboardLayout
      title={t.dashboards.shgTitle}
      subtitle={dashboard?.groupName || 'Self-Help Group Management'}
      navItems={shgNavItems}
    >
      {loading ? (
        <div className="text-center py-5">{t.common.loading}</div>
      ) : !dashboard ? (
        <div className="alert alert-warning">Unable to load SHG dashboard.</div>
      ) : (
        <>
          {dashboard.verificationStatus === 'PENDING' && (
            <div className="alert alert-warning">{t.dashboards.pendingApprovalBanner}</div>
          )}
          {dashboard.verificationStatus === 'REJECTED' && (
            <div className="alert alert-danger">
              {t.dashboards.rejectedBanner} {dashboard.rejectionReason}
            </div>
          )}
          {dashboard.verificationStatus === 'SUSPENDED' && (
            <div className="alert alert-danger">
              {t.dashboards.suspendedBanner} {dashboard.rejectionReason}
            </div>
          )}

          <div className="d-flex justify-content-between align-items-center mb-3">
            <div className="d-flex align-items-center gap-2">
              <span className="small text-muted">Verification Status:</span>
              <StatusBadge status={dashboard.verificationStatus} />
            </div>
            {dashboard.verificationStatus === 'VERIFIED' && (
              <Link to="/shg/add-product" className="btn btn-portal-saffron btn-sm">
                <i className="bi bi-plus-lg me-1" />
                Add New Product
              </Link>
            )}
          </div>

          <div className="row g-3 mb-4">
            <div className="col-sm-6 col-xl-3">
              <div className="stat-card">
                <div className="small text-muted">Group Members</div>
                <div className="fs-3 fw-bold text-success">{dashboard.totalMembers}</div>
              </div>
            </div>
            <div className="col-sm-6 col-xl-3">
              <div className="stat-card saffron">
                <div className="small text-muted">Products (Live / Total)</div>
                <div className="fs-3 fw-bold text-warning-emphasis">
                  {dashboard.approvedProducts} / {dashboard.totalProducts}
                </div>
              </div>
            </div>
            <div className="col-sm-6 col-xl-3">
              <div className="stat-card">
                <div className="small text-muted">Total Orders</div>
                <div className="fs-3 fw-bold text-success">{dashboard.totalOrders}</div>
              </div>
            </div>
            <div className="col-sm-6 col-xl-3">
              <div className="stat-card saffron">
                <div className="small text-muted">Total Revenue</div>
                <div className="fs-4 fw-bold text-warning-emphasis">{formatCurrency(dashboard.totalRevenue)}</div>
              </div>
            </div>
          </div>

          <div className="portal-card p-4">
            <h5 className="fw-bold mb-3">Best-Selling Products</h5>
            {!dashboard.bestSellingProducts?.length ? (
              <p className="text-muted mb-0">No sales recorded yet.</p>
            ) : (
              <div className="table-responsive">
                <table className="table align-middle mb-0">
                  <thead>
                    <tr className="small text-muted">
                      <th>Product</th>
                      <th>Units Sold</th>
                      <th>Revenue</th>
                    </tr>
                  </thead>
                  <tbody>
                    {dashboard.bestSellingProducts.map((p) => (
                      <tr key={p.productId}>
                        <td className="fw-semibold">{p.productName}</td>
                        <td>{p.unitsSold}</td>
                        <td className="fw-semibold text-success">{formatCurrency(p.revenue)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </>
      )}
    </DashboardLayout>
  );
}
