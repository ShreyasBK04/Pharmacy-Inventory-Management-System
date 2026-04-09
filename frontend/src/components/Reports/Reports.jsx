import React, { useState } from 'react';
import { reportService } from '../../services';
import { useFetch } from '../../hooks/useFetch';
import {
  BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer,
  PieChart, Pie, Cell, Legend
} from 'recharts';
import './Reports.css';
import { BarChart2 } from 'lucide-react';

const COLORS = ['#00e5a0','#4d9eff','#ffa940','#a78bfa','#ff4d6d','#00c4d4','#ffde59','#ff7b54'];
const fmt = (n) => `₹${new Intl.NumberFormat('en-IN', { maximumFractionDigits: 0 }).format(n || 0)}`;

export default function Reports() {
  const [start, setStart] = useState(() => {
    const d = new Date(); d.setDate(1);
    return d.toISOString().slice(0,10);
  });
  const [end, setEnd] = useState(new Date().toISOString().slice(0,10));
  const [queried, setQueried] = useState(null);

  const { data: dashboard } = useFetch(() => reportService.getDashboard());
  const { data: topMeds } = useFetch(() => reportService.getTopMedicines(10));
  const { data: invValue } = useFetch(() => reportService.getInventoryValue());

  const topMedsData = Array.isArray(topMeds)
    ? topMeds.map(m => ({ name: m.medicineName || m[0], sold: Number(m.totalSold || m[1] || 0) }))
    : [];

  const invValueData = invValue
    ? Object.entries(invValue).map(([name, value]) => ({ name, value: Number(value) }))
    : [];

  const handleSummaryQuery = async (e) => {
    e.preventDefault();
    try {
      const s = new Date(start).toISOString();
      const endDate = new Date(end); endDate.setHours(23,59,59);
      const res = await reportService.getSalesSummary(s, endDate.toISOString());
      setQueried(res.data?.data);
    } catch { setQueried(null); }
  };

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h1 className="page-title">Reports</h1>
          <p className="page-subtitle">Analytics and insights</p>
        </div>
      </div>

      {/* Summary cards */}
      <div className="grid grid-4" style={{ marginBottom: 24 }}>
        {[
          { label: 'Total Medicines', value: dashboard?.totalMedicines },
          { label: 'Inventory Value', value: fmt(dashboard?.totalInventoryValue) },
          { label: "Today's Revenue", value: fmt(dashboard?.todaySaleAmount) },
          { label: 'Active Alerts', value: dashboard?.activeAlertCount },
        ].map(({ label, value }) => (
          <div key={label} className="card" style={{ textAlign: 'center' }}>
            <div style={{ fontSize: 26, fontFamily: 'Syne', fontWeight: 800, color: 'var(--accent)' }}>{value ?? '—'}</div>
            <div style={{ fontSize: 12, color: 'var(--text-muted)', marginTop: 4 }}>{label}</div>
          </div>
        ))}
      </div>

      <div className="grid grid-2" style={{ marginBottom: 24 }}>
        {/* Top medicines bar chart */}
        <div className="card">
          <h3 style={{ fontSize: 15, marginBottom: 20 }}>Top Selling Medicines</h3>
          {topMedsData.length > 0 ? (
            <ResponsiveContainer width="100%" height={260}>
              <BarChart data={topMedsData} layout="vertical" margin={{ left: 0, right: 20 }}>
                <XAxis type="number" tick={{ fill: 'var(--text-dim)', fontSize: 11 }} axisLine={false} tickLine={false} />
                <YAxis type="category" dataKey="name" tick={{ fill: 'var(--text-muted)', fontSize: 11 }} width={110} axisLine={false} tickLine={false} />
                <Tooltip
                  contentStyle={{ background: 'var(--bg-card)', border: '1px solid var(--border)', borderRadius: 8, fontSize: 12 }}
                  cursor={{ fill: 'rgba(255,255,255,0.03)' }}
                  formatter={v => [v, 'Units sold']}
                />
                <Bar dataKey="sold" radius={[0,4,4,0]}>
                  {topMedsData.map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} />)}
                </Bar>
              </BarChart>
            </ResponsiveContainer>
          ) : (
            <div className="empty-state"><BarChart2 size={36} /><p>No sales data yet</p></div>
          )}
        </div>

        {/* Inventory value pie chart */}
        <div className="card">
          <h3 style={{ fontSize: 15, marginBottom: 20 }}>Inventory Value by Category</h3>
          {invValueData.length > 0 ? (
            <ResponsiveContainer width="100%" height={260}>
              <PieChart>
                <Pie data={invValueData} dataKey="value" nameKey="name" cx="50%" cy="50%" outerRadius={90} label={({ name, percent }) => `${name} ${(percent*100).toFixed(0)}%`} labelLine={false}>
                  {invValueData.map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} />)}
                </Pie>
                <Tooltip formatter={v => [fmt(v), 'Value']} contentStyle={{ background: 'var(--bg-card)', border: '1px solid var(--border)', borderRadius: 8, fontSize: 12 }} />
                <Legend wrapperStyle={{ fontSize: 12, color: 'var(--text-muted)' }} />
              </PieChart>
            </ResponsiveContainer>
          ) : (
            <div className="empty-state"><p>No inventory data</p></div>
          )}
        </div>
      </div>

      {/* Sales summary by date range */}
      <div className="card">
        <h3 style={{ fontSize: 15, marginBottom: 16 }}>Sales Summary by Date Range</h3>
        <form onSubmit={handleSummaryQuery} style={{ display: 'flex', gap: 12, alignItems: 'flex-end', flexWrap: 'wrap', marginBottom: 20 }}>
          <div className="form-group">
            <label className="form-label">From</label>
            <input className="form-input" type="date" value={start} onChange={e => setStart(e.target.value)} />
          </div>
          <div className="form-group">
            <label className="form-label">To</label>
            <input className="form-input" type="date" value={end} onChange={e => setEnd(e.target.value)} />
          </div>
          <button type="submit" className="btn btn-primary">Generate</button>
        </form>

        {queried && (
          <div className="grid grid-3" style={{ gap: 12 }}>
            {[
              { label: 'Total Transactions', value: queried.totalTransactions },
              { label: 'Total Revenue', value: fmt(queried.totalRevenue) },
              { label: 'Date Range', value: `${new Date(queried.startDate).toLocaleDateString('en-IN')} → ${new Date(queried.endDate).toLocaleDateString('en-IN')}` },
            ].map(({ label, value }) => (
              <div key={label} style={{ background: 'var(--bg)', border: '1px solid var(--border)', borderRadius: 'var(--radius-sm)', padding: '14px 16px' }}>
                <div style={{ fontSize: 22, fontFamily: 'Syne', fontWeight: 800, color: 'var(--accent)' }}>{value}</div>
                <div style={{ fontSize: 12, color: 'var(--text-muted)', marginTop: 4 }}>{label}</div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
