import axios from 'axios';
import auth from './auth';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
  timeout: 30000,
  headers: { 'Content-Type': 'application/json' },
});

api.interceptors.request.use(
  (config) => {
    try {
      const token = auth.getToken();
      if (token) {
        config.headers = config.headers || {};
        (config.headers as any).Authorization = `Bearer ${token}`;
      }
    } catch {}
    return config;
  },
  (err) => Promise.reject(err)
);

api.interceptors.response.use(
  (r) => r,
  (err) => {
    try {
      const status = err?.response?.status;
      const reqUrl = err?.config?.url || '';
      if (status === 401 || status === 403) {
        const publicGetPatterns = ['/timeslot', '/service', '/branch'];
        const method = (err?.config?.method || '').toLowerCase();
        const isPublicGet =
          method === 'get' && publicGetPatterns.some((pattern) => (reqUrl || '').includes(pattern));
        if (!isPublicGet) {
          auth.clearAuth();
          try {
            window.dispatchEvent(new Event('auth:logout'));
          } catch {}
        }
      }
    } catch {}
    return Promise.reject(err);
  }
);

export default api;
