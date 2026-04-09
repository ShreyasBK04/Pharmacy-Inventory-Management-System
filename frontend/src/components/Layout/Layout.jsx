import React, { useEffect, useState } from 'react';
import { Outlet } from 'react-router-dom';
import Sidebar from './Sidebar';
import { alertService } from '../../services';

export default function Layout() {
  const [alertCount, setAlertCount] = useState(0);

  useEffect(() => {
    const fetchAlerts = async () => {
      try {
        const res = await alertService.getActive();
        setAlertCount(res.data?.data?.length || 0);
      } catch {}
    };
    fetchAlerts();
    const interval = setInterval(fetchAlerts, 60000);
    return () => clearInterval(interval);
  }, []);

  return (
    <div className="layout">
      <Sidebar alertCount={alertCount} />
      <main className="main-content">
        <Outlet />
      </main>
    </div>
  );
}
