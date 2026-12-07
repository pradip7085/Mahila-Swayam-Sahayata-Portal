import { useEffect, useState } from 'react';
import DashboardLayout from '../../layouts/DashboardLayout';
import { shgService } from '../../services/portalService';
import { formatCurrency } from '../../utils/formatters';
import { shgNavItems } from './ShgDashboardPage';

export default function ShgReportsPage() {
  const [dashboard, setDashboard] = useState(null);

  useEffect(() => {
    shgService.getDashboard().then(setDashboard).catch(() => {});
  }, []);

  return (
    <DashboardLayout title="Sales Reports" subtitle="Track total revenue, monthly sales, and top-performing products" navItems={shgNavItems}>
      {!dashboard ? (
        <div className="text-center py-5">Loading reports...</div>
      ) : (
        <>
          <div className="row g-3 mb-4">
            <div className="col-md-4">
              <div className="stat-card">
                <div className="small text-muted">Total Lifetime Revenue</div>
                <div className="fs-3 fw-bold text-success">{formatCurrency(dashboard.totalRevenue)}</div>
              </div>
            </div>
            <div className="col-md-4">
              <div className="stat-card saffron">
                <div className="small text-muted">This Month&apos;s Revenue</div>
                <div className="fs-3 fw-bold text-warning-emphasis">{formatCurrency(dashboard.monthlyRevenue)}</div>
              </div>
            </div>
            <div className="col-md-4">
              <div className="stat-card">
                <div className="small text-muted">Total Orders Fulfilled/Active</div>
                <div className="fs-3 fw-bold text-success">{dashboard.totalOrders}</div>
              </div>
            </div>
          </div>

          <div className="portal-card p-4">
            <h5 className="fw-bold mb-3">Best-Selling Products Breakdown</h5>
            {!dashboard.bestSellingProducts?.length ? (
              <p className="text-muted mb-0">No product sales recorded yet.</p>
            ) : (
              <div className="table-responsive">
                <table className="table align-middle mb-0">
                  <thead>
                    <tr className="small text-muted">
                      <th>Rank</th>
                      <th>Product Name</th>
                      <th>Units Sold</th>
                      <th>Total Sales</th>
                    </tr>
                  </thead>
                  <tbody>
                    {dashboard.bestSellingProducts.map((item, idx) => (
                      <tr key={item.productId}>
                        <td className="fw-bold text-success">#{idx + 1}</td>
                        <td className="fw-semibold">{item.productName}</td>
                        <td>{item.unitsSold}</td>
                        <td className="fw-bold text-success">{formatCurrency(item.revenue)}</td>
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
