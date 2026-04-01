import axios from 'axios'

/** 接口前缀，生产环境可通过 VITE_API_BASE 覆盖 */
const baseURL = import.meta.env.VITE_API_BASE || '/api'

export const apiClient = axios.create({
  baseURL,
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
})

export { baseURL as apiBaseURL }
