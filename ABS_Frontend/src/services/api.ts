import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL  || 'http://localhost:8080',
  timeout: 1000000,
  headers: {
    'Content-Type': 'application/json',
  },
})

export default api

// Attach token from localStorage to Authorization header for all requests
api.interceptors.request.use((config) => {
  try {
    const t = localStorage.getItem('token')
    if (t) {
      config.headers = config.headers || {}
      ;(config.headers as any).Authorization = `Bearer ${t}`
    }
  } catch (e) {
    // ignore
  }
  return config
}, (err) => Promise.reject(err))