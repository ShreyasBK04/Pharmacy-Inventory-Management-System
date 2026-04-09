import React, { useState, useCallback } from 'react';
import { alertService } from '../../services';
import { useFetch } from '../../hooks/useFetch';
import toast from 'react-hot-toast';
import { Bell, CheckCircle, AlertTriangle, Clock } from 'lucide-react';
import './Alerts.css';

const FILTERS = ['ALL', 'LOW_STOCK', 'EXPIRY_WARNING', 'EXPIRED'];

export default function Alerts() {
  const [filter, setFilter] = useState('ALL');

  const fetcher = useCallback(() =>
    filter === 'ALL' ? alertService.getActive() : alertService.getByType(filter),
    [filter]
  );

  const { data, loading, refetch } = useFetch(fetcher, [filter]);
  const alerts = Array.isArray(data) ? data : [];

  const handleResolve = async (alertId) => {
    try {
      await alertService.resolve(alertId);
      toast.success('Alert resolved');
      refetch();
    } catch {
      toast.error('Failed to resolve alert');
    }
  };

  const getAlertStyle = (type) => {
    if (type === 'LOW_STOCK') return { color: 'warning', icon: AlertTriangle };
    if (type === 'EXPIRY_WARNING') return { color: 'warning', icon: Clock };
    return { color: 'danger', icon: AlertTriangle };
  };

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h1 className="page-title">Alerts</h1>
          <p className="page-subtitle">{alerts.length} active alert{alerts.length !== 1 ? 's' : ''}</p>
        </div>
      </div>

      {/* Filter tabs */}
      <div className="alert-filters card card-sm" style={{ marginBottom: 16 }}>
        {FILTERS.map(f => (
          <button
            key={f}
            className={`alert-filter-btn ${filter === f ? 'active' : ''}`}
            onClick={() => setFilter(f)}
          >
            {f.replace('_', ' ')}
          </button>
        ))}
      </div>

      {loading ? (
        <div style={{ display: 'flex', justifyContent: 'center', padding: 60 }}>
          <div className="spinner" style={{ width: 28, height: 28 }} />
        </div>
      ) : alerts.length === 0 ? (
        <div className="card">
          <div className="empty-state">
            <Bell size={40} />
            <p>No {filter !== 'ALL' ? filter.replace('_', ' ').toLowerCase() : 'active'} alerts</p>
          </div>
        </div>
      ) : (
        <div className="alerts-list">
          {alerts.map(alert => {
            const { color, icon: Icon } = getAlertStyle(alert.alertType);
            return (
              <div key={alert.alertId} className={`alert-card card alert-${color}`}>
                <div className="alert-icon-wrap" style={{ color: `var(--${color})`, background: `var(--${color}-dim)` }}>
                  <Icon size={16} />
                </div>
                <div className="alert-body">
                  <div className="alert-medicine">{alert.medicine?.name}</div>
                  <div className="alert-message">{alert.message}</div>
                  <div className="alert-meta">
                    <span className={`badge badge-${color === 'warning' ? 'warning' : 'danger'}`}>
                      {alert.alertType.replace('_', ' ')}
                    </span>
                    <span className="text-dim text-sm">
                      {new Date(alert.createdAt).toLocaleString('en-IN')}
                    </span>
                  </div>
                </div>
                <button
                  className="btn btn-ghost btn-sm"
                  onClick={() => handleResolve(alert.alertId)}
                  title="Mark as resolved"
                >
                  <CheckCircle size={14} /> Resolve
                </button>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
