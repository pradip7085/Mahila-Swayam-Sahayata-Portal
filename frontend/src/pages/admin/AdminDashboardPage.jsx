import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useLanguage } from '../../context/LanguageContext';
import DashboardLayout from '../../layouts/DashboardLayout';
import { adminService } from '../../services/portalService';
import { formatCurrency } from '../../utils/formatters';

export const adminNavItems = [
  { to: '/admin/dashboard', label: 'Admin Dashboard', icon: 'bi-speedometer2' },
  { to: '/admin/shgs', label: 'SHG Verification', icon: 'bi-patch-check' },
  { to: '/admin/products', label: 'Product Approval', icon: 'bi-box-seam' },
  { to: '/admin/categories', label: 'Categories', icon: 'bi-tags' },
  { to: '/admin/orders', label: 'Order Management', icon: 'bi-truck' },
  { to: '/admin/users', label: 'User Management', icon: 'bi-people' },
  { to: '/admin/reports', label: 'Reports & Activity', icon: 'bi-graph-up' }
];

export default function AdminDashboardPage() {
  const { t } = useLanguage();
  const [stats, setStats] = useState(null);

  useEffect(() => {
    adminService.getDashboard().then(setStats).catch(() => {});
  }, []);

  return (
    <DashboardLayout title={t.dashboards.adminTitle} subtitle="Platform governance, verifications, and revenue overview" navItems={adminNavItems}>
      {!stats ? (
        <div className="text-center py-5">{t.common.loading}</div>
      ) : (
        <>
          <div className="row g-3 mb-4">
            <div className="col-sm-6 col-xl-4">
              <div className="stat-card">
                <div className="small text-muted">Total Registered Users</div>
                <div className="fs-3 fw-bold text-success">{stats.totalUsers}</div>
                <small className="text-muted">Customers: {stats.totalCustomers}</small>
              </div>
            </div>
            <div className="col-sm-6 col-xl-4">
              <div className="stat-card saffron">
                <div className="small text-muted">SHGs (Verified / Total)</div>
                <div className="fs-3 fw-bold text-warning-emphasis">{stats.verifiedShgs} / {stats.totalShgs}</div>
                <small className="text-danger fw-semibold">Pending Approvals: {stats.pendingShgApprovals}</small>
              </div>
            </div>
            <div className="col-sm-6 col-xl-4">
              <div className="stat-card">
                <div className="small text-muted">Total Products</div>
                <div className="fs-3 fw-bold text-success">{stats.totalProducts}</div>
                <small className="text-danger fw-semibold">Pending Approvals: {stats.pendingProductApprovals}</small>
              </div>
            </div>
            <div className="col-sm-6 col-xl-4">
              <div className="stat-card">
                <div className="small text-muted">Total Orders</div>
                <div className="fs-3 fw-bold text-success">{stats.totalOrders}</div>
                <small className="text-muted">Delivered: {stats.deliveredOrders}</small>
              </div>
            </div>
            <div className="col-sm-6 col-xl-4">
              <div className="stat-card saffron">
                <div className="small text-muted">Total Sales</div>
                <div className="fs-3 fw-bold text-warning-emphasis">{formatCurrency(stats.totalSales)}</div>
              </div>
            </div>
            <div className="col-sm-6 col-xl-4">
              <div className="stat-card">
                <div className="small text-muted">Monthly Revenue</div>
                <div className="fs-3 fw-bold text-success">{formatCurrency(stats.monthlyRevenue)}</div>
              </div>
            </div>
          </div>

          <div className="row g-3">
            <div className="col-md-6">
              <div className="portal-card p-4">
                <h5 className="fw-bold mb-2">Pending SHG Verifications</h5>
                <p className="small text-muted">Review newly registered Self-Help Groups across Maharashtra.</p>
                <Link to="/admin/shgs" className="btn btn-portal-saffron btn-sm">
                  Review SHGs ({stats.pendingShgApprovals})
                </Link>
              </div>
            </div>
            <div className="col-md-6">
              <div className="portal-card p-4">
                <h5 className="fw-bold mb-2">Pending Product Approvals</h5>
                <p className="small text-muted">Approve or reject newly submitted handmade products.</p>
                <Link to="/admin/products" className="btn btn-portal-primary btn-sm">
                  Review Products ({stats.pendingProductApprovals})
                </Link>
              </div>
            </div>
          </div>
        </>
      )}
    </DashboardLayout>
  );
}
