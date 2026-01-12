import axios from 'axios'
import auth from './auth'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
  timeout: 1000000,
  headers: {
    'Content-Type': 'application/json',
  },
})

// Attach token from auth helper for all requests
api.interceptors.request.use((config) => {
  try {
    const t = auth.getToken()
    if (t) {
      config.headers = config.headers || {}
      ;(config.headers as any).Authorization = `Bearer ${t}`
    }
  } catch (e) {
    // ignore
  }
  return config
}, (err) => Promise.reject(err))

// Handle auth errors globally (401/403) -> clear auth and emit event
api.interceptors.response.use((r) => r, (err) => {
  try {
    const status = err?.response?.status
    const reqUrl = err?.config?.url || ''
    // Don't auto-redirect on failed login attempts (so the login page can show the error)
    const isLoginAttempt = reqUrl.includes('/user/login')
    if (status === 401 || status === 403) {
      auth.clearAuth()
      try { window.dispatchEvent(new Event('auth:logout')) } catch {}
      // redirect for other endpoints but not during login attempt
      if (!isLoginAttempt && typeof window !== 'undefined') window.location.href = '/login'
    }
  } catch (e) {}
  return Promise.reject(err)
})

export default api