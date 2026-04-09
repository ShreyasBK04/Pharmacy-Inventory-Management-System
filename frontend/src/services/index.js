import api from './api';

// Auth
export const authService = {
  login: (data) => api.post('/auth/login', data),
  signup: (data) => api.post('/auth/signup', data),
};

// Medicines
export const medicineService = {
  getAll: (page = 0, size = 20) => api.get(`/medicines?page=${page}&size=${size}`),
  getById: (id) => api.get(`/medicines/${id}`),
  search: (keyword, page = 0) => api.get(`/medicines/search?keyword=${keyword}&page=${page}&size=20`),
  getLowStock: () => api.get('/medicines/low-stock'),
  getByCategory: (cat, page = 0) => api.get(`/medicines/category/${cat}?page=${page}&size=20`),
  create: (data) => api.post('/medicines', data),
  update: (id, data) => api.put(`/medicines/${id}`, data),
  delete: (id) => api.delete(`/medicines/${id}`),
};

// Batches
export const batchService = {
  getByMedicine: (medicineId) => api.get(`/batches/medicine/${medicineId}`),
  getExpiring: (days = 30) => api.get(`/batches/expiring/${days}`),
  getExpired: () => api.get('/batches/expired'),
  create: (data) => api.post('/batches', data),
  delete: (id) => api.delete(`/batches/${id}`),
};

// Sales
export const salesService = {
  create: (data) => api.post('/sales', data),
  getAll: (page = 0) => api.get(`/sales?page=${page}&size=20`),
  getById: (id) => api.get(`/sales/${id}`),
  getByDateRange: (start, end, page = 0) =>
    api.get(`/sales/by-date-range?start=${start}&end=${end}&page=${page}&size=20`),
};

// Alerts
export const alertService = {
  getActive: () => api.get('/alerts'),
  getByType: (type) => api.get(`/alerts/type/${type}`),
  getByMedicine: (id) => api.get(`/alerts/medicine/${id}`),
  resolve: (id) => api.put(`/alerts/${id}/resolve`),
};

// Suppliers
export const supplierService = {
  getAll: (page = 0) => api.get(`/suppliers?page=${page}&size=20`),
  create: (data) => api.post('/suppliers', data),
  update: (id, data) => api.put(`/suppliers/${id}`, data),
  delete: (id) => api.delete(`/suppliers/${id}`),
};

// Reports
export const reportService = {
  getDashboard: () => api.get('/reports/dashboard'),
  getTopMedicines: (limit = 10) => api.get(`/reports/top-medicines?limit=${limit}`),
  getSalesSummary: (start, end) => api.get(`/reports/sales-summary?start=${start}&end=${end}`),
  getInventoryValue: () => api.get('/reports/inventory-value'),
};
