import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080'
})

api.interceptors.request.use((config) => {
  const protectedRoute = config.url?.startsWith('/dashboard') || config.url?.startsWith('/brokers') || config.url?.startsWith('/agencies')
  if (protectedRoute) {
    const token = localStorage.getItem('imob_auth_token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    } else if (import.meta.env.VITE_DASHBOARD_API_KEY) {
      config.headers['X-API-KEY'] = import.meta.env.VITE_DASHBOARD_API_KEY
    }
  }
  return config
})

export default api
