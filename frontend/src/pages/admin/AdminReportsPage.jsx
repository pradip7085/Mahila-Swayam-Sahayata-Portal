import { useEffect, useState } from 'react';
import StatusBadge from '../../components/StatusBadge';
import DashboardLayout from '../../layouts/DashboardLayout';
import { adminService } from '../../services/portalService';
import { formatCurrency, formatDate } from '../../utils/formatters';
import { adminNavItems } from './AdminDashboardPage';

export default function AdminReportsPage() {
  const [stats, setStats] = useState(null);
  const [transactions, setTransactions] = useState([]);

  useEffect(() => {
    adminService.getDashboard().then(setStats).catch(() => {});
    adminService.getTransactions().then(setTransactions).catch(() => {});
  }, []);

  return (
    <DashboardLayout title="Platform Reports & Transactions" subtitle="Financial monitoring and payment ledger" navItems={adminNavItems}>
      {stats && (
        <div className="row g-3 mb-4">
          <div className="col-md-4">
            <div className="stat-card">
              <div className="small text-muted">Total Sales Volume</div>
              <div className="fs-3 fw-bold text-success">{formatCurrency(stats.totalSales)}</div>
            </div>
          </div>
          <div className="col-md-4">
            <div className="stat-card saffron">
              <div className="small text-muted">Current Month Revenue</div>
              <div className="fs-3 fw-bold text-warning-emphasis">{formatCurrency(stats.monthlyRevenue)}</div>
            </div>
          </div>
          <div className="col-md-4">
            <div className="stat-card">
              <div className="small text-muted">Delivered Orders</div>
              <div className="fs-3 fw-bold text-success">{stats.deliveredOrders}</div>
            </div>
          </div>
        </div>
      )}

      <div className="portal-card p-3">
        <h5 className="fw-bold mb-3 px-2 pt-2">Payment Transactions</h5>
        <div className="table-responsive">
          <table className="table align-middle mb-0">
            <thead>
              <tr className="small text-muted">
                <th>Payment ID</th>
                <th>Method</th>
                <th>Provider</th>
                <th>Reference</th>
                <th>Amount</th>
                <th>Status</th>
                <th>Paid Date</th>
              </tr>
            </thead>
            <tbody>
              {transactions.map((tx) => (
                <tr key={tx.id}>
                  <td>#{tx.id}</td>
                  <td>{tx.paymentMethod}</td>
                  <td>{tx.provider}</td>
                  <td className="small">{tx.transactionReference || tx.gatewayOrderId || '-'}</td>
                  <td className="fw-semibold text-success">{formatCurrency(tx.amount)}</td>
                  <td><StatusBadge status={tx.paymentStatus} /></td>
                  <td className="small">{formatDate(tx.paymentDate)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </DashboardLayout>
  );
}
