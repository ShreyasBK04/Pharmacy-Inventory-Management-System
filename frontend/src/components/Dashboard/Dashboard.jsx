import React from 'react';
import { useFetch } from '../../hooks/useFetch';
import { reportService, alertService, batchService } from '../../services';
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, Cell } from 'recharts';
import { TrendingUp, Package, AlertTriangle, Clock, IndianRupee, ShoppingCart } from 'lucide-react';
import './Dashboard.css';

const fmt = (n) => new Intl.NumberFormat('en-IN', { maximumFractionDigits: 0 }).format(n || 0);
const fmtCurrency = (n) => `₹${fmt(n)}`;

function StatCard({ icon: Icon, label, value, color, sub }) {
  return (
    <div className="stat-card card">
      <div className="stat-icon" style={{ color: `var(--${color})`, background: `var(--${color}-dim)` }}>
        <Icon size={18} />
      </div>
      <div className="stat-info">
        <div className="stat-value">{value}</div>
        <div className="stat-label">{label}</div>
        {sub && <div className="stat-sub">{sub}</div>}
      </div>
    </div>
  );
}

const CHART_COLORS = ['#00e5a0', '#4d9eff', '#ffa940', '#a78bfa', '#ff4d6d',
                      '#00c4d4', '#ffde59', '#ff7b54', '#b8f0c0', '#c9b8ff'];

export default function Dashboard() {
  const { data: dashboard, loading } = useFetch(() => reportService.getDashboard());
  const { data: topMeds } = useFetch(() => reportService.getTopMedicines(8));
  const { data: alerts } = useFetch(() => alertService.getActive());
  const { data: expiring } = useFetch(() => batchService.getExpiring(30));

  const topMedsData = Array.isArray(topMeds)
    ? topMeds.map(m => ({ name: m.medicineName || m.medicine_name || m[0], sold: Number(m.totalSold || m[1] || 0) }))
    : [];

  if (loading) return (
    <div className="page" style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', minHeight: '60vh' }}>
      <div className="spinner" style={{ width: 32, height: 32 }} />
    </div>
  );

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h1 className="page-title">Dashboard</h1>
          <p className="page-subtitle">Overview of your pharmacy inventory</p>
        </div>
        <div className="text-sm text-muted">{new Date().toLocaleDateString('en-IN', { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric' })}</div>
      </div>

      {/* Stat cards */}
      <div className="grid grid-4" style={{ marginBottom: 24 }}>
        <StatCard icon={Package} label="Total Medicines" value={fmt(dashboard?.totalMedicines)} color="accent" />
        <StatCard icon={IndianRupee} label="Inventory Value" value={fmtCurrency(dashboard?.totalInventoryValue)} color="info" />
        <StatCard icon={ShoppingCart} label="Today's Sales" value={fmtCurrency(dashboard?.todaySaleAmount)} color="purple" sub={`${fmt(dashboard?.todaySaleCount)} transactions`} />
        <StatCard icon={AlertTriangle} label="Active Alerts" value={fmt(dashboard?.activeAlertCount)} color="danger" />
      </div>

      <div className="grid grid-4" style={{ marginBottom: 28 }}>
        <StatCard icon={TrendingUp} label="Low Stock" value={fmt(dashboard?.lowStockCount)} color="warning" sub="below reorder level" />
        <StatCard icon={Clock} label="Expiring (30d)" value={fmt(dashboard?.expiringIn30DaysCount)} color="warning" sub="batches" />
        <StatCard icon={Package} label="Expired Batches" value={fmt(dashboard?.expiredBatchCount)} color="danger" />
        <div className="card" style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', flexDirection: 'column', gap: 4 }}>
          <div style={{ fontSize: 28, fontFamily: 'Syne', fontWeight: 800, color: 'var(--accent)' }}>
            {dashboard?.totalMedicines > 0
              ? `${Math.round(((dashboard?.totalMedicines - dashboard?.lowStockCount) / dashboard?.totalMedicines) * 100)}%`
              : '—'}
          </div>
          <div className="text-sm text-muted">Stock Health</div>
        </div>
      </div>

      <div className="grid grid-2" style={{ marginBottom: 24 }}>
        {/* Top medicines chart */}
        <div className="card">
          <div className="flex-between" style={{ marginBottom: 20 }}>
            <h3 style={{ fontSize: 15 }}>Top Selling Medicines</h3>
            <span className="badge badge-success">All time</span>
          </div>
          {topMedsData.length > 0 ? (
            <ResponsiveContainer width="100%" height={220}>
              <BarChart data={topMedsData} layout="vertical" margin={{ left: 0, right: 16 }}>
                <XAxis type="number" tick={{ fill: 'var(--text-dim)', fontSize: 11 }} axisLine={false} tickLine={false} />
                <YAxis type="category" dataKey="name" tick={{ fill: 'var(--text-muted)', fontSize: 11 }} width={100} axisLine={false} tickLine={false} />
                <Tooltip
                  contentStyle={{ background: 'var(--bg-card)', border: '1px solid var(--border)', borderRadius: 8, fontSize: 12 }}
                  cursor={{ fill: 'rgba(255,255,255,0.03)' }}
                  formatter={(v) => [v, 'Units sold']}
                />
                <Bar dataKey="sold" radius={[0, 4, 4, 0]}>
                  {topMedsData.map((_, i) => <Cell key={i} fill={CHART_COLORS[i % CHART_COLORS.length]} />)}
                </Bar>
              </BarChart>
            </ResponsiveContainer>
          ) : (
            <div className="empty-state"><p>No sales data yet</p></div>
          )}
        </div>

        {/* Recent alerts */}
        <div className="card">
          <div className="flex-between" style={{ marginBottom: 20 }}>
            <h3 style={{ fontSize: 15 }}>Active Alerts</h3>
            <span className="badge badge-danger">{alerts?.length || 0} unresolved</span>
          </div>
          <div className="alert-list">
            {alerts?.length > 0 ? alerts.slice(0, 6).map(a => (
              <div key={a.alertId} className="dash-alert-item">
                <div className={`dash-alert-dot ${a.alertType === 'LOW_STOCK' ? 'warning' : 'danger'}`} />
                <div>
                  <div style={{ fontSize: 12, fontWeight: 500, color: 'var(--text)' }}>{a.medicine?.name}</div>
                  <div style={{ fontSize: 11, color: 'var(--text-muted)' }}>{a.message}</div>
                </div>
                <span className={`badge ${a.alertType === 'LOW_STOCK' ? 'badge-warning' : 'badge-danger'}`} style={{ marginLeft: 'auto', fontSize: 10 }}>
                  {a.alertType.replace('_', ' ')}
                </span>
              </div>
            )) : (
              <div className="empty-state" style={{ padding: '30px 20px' }}>
                <p>No active alerts 🎉</p>
              </div>
            )}
          </div>
        </div>
      </div>

      {/* Expiring batches table */}
      {expiring?.length > 0 && (
        <div className="card">
          <div className="flex-between" style={{ marginBottom: 16 }}>
            <h3 style={{ fontSize: 15 }}>Expiring Soon (next 30 days)</h3>
            <span className="badge badge-warning">{expiring.length} batches</span>
          </div>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Medicine</th>
                  <th>Batch No.</th>
                  <th>Expiry Date</th>
                  <th>Qty Remaining</th>
                  <th>Days Left</th>
                </tr>
              </thead>
              <tbody>
                {expiring.slice(0, 8).map(b => {
                  const daysLeft = Math.ceil((new Date(b.expiryDate) - new Date()) / (1000 * 60 * 60 * 24));
                  return (
                    <tr key={b.batchId}>
                      <td style={{ color: 'var(--text)', fontWeight: 500 }}>{b.medicine?.name}</td>
                      <td className="font-mono">{b.batchNumber}</td>
                      <td>{b.expiryDate}</td>
                      <td>{b.quantity}</td>
                      <td>
                        <span className={`badge ${daysLeft <= 7 ? 'badge-danger' : 'badge-warning'}`}>
                          {daysLeft}d
                        </span>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
