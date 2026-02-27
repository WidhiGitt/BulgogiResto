// src/api.ts
import axios from 'axios';

// Ganti BASE_URL sesuai lokasi folder PHP kamu di XAMPP
const BASE_URL = 'http://localhost/MobileApp-BulgogiResto';

const api = axios.create({ baseURL: BASE_URL });

// ─── Auth ─────────────────────────────────────────────────────────────────────
export const authAPI = {
  login:      (data: any) => api.post('/auth.php?action=login', data),
  register:   (data: any) => api.post('/auth.php?action=register', data),
};

// ─── Categories ───────────────────────────────────────────────────────────────
export const categoryAPI = {
  getAll: () => api.get('/categories.php'),
};

// ─── Menu ─────────────────────────────────────────────────────────────────────
export const menuAPI = {
  getAll:  (params: any = {}) => api.get('/menus.php', { params }),
  getOne:  (id: number | string) => api.get('/menus.php', { params: { id } }),
  create:  (data: any) => api.post('/menus.php', data),
  update:  (data: any) => api.patch('/menus.php', data),
  remove:  (id: number | string) => api.delete('/menus.php', { params: { id } }),
};

// ─── Orders ───────────────────────────────────────────────────────────────────
export const orderAPI = {
  create:       (data: any) => api.post('/orders.php', data),
  getAll:       (params: any) => api.get('/orders.php', { params }),
  getByUser:    (uid: number | string) => api.get('/orders.php', { params: { id_user: uid } }),
  getByCode:    (code: string) => api.get('/orders.php', { params: { code } }),
  getOne:       (id: number | string) => api.get('/orders.php', { params: { id } }),
  updateStatus: (data: any) => api.patch('/orders.php', data),
};

// ─── Tables ───────────────────────────────────────────────────────────────────
export const tableAPI = {
  getAll:  () => api.get('/tables.php'),
  create:  (data: any) => api.post('/tables.php', data),
  update:  (data: any) => api.patch('/tables.php', data),
  remove:  (id: number | string) => api.delete('/tables.php', { params: { id } }),
};

// ─── Daily Stock ──────────────────────────────────────────────────────────────
export const stockAPI = {
  getByDate: (date: string) => api.get('/daily_stocks.php', { params: { date } }),
  save:      (data: any) => api.post('/daily_stocks.php', data),
  update:    (data: any) => api.patch('/daily_stocks.php', data),
};

// ─── Stats ────────────────────────────────────────────────────────────────────
export const statsAPI = {
  get: (range: string = 'today') => api.get('/stats.php', { params: { range } }),
};

export default api;