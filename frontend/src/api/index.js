import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  timeout: 90000
})

// 请求拦截器：自动带 token
api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

// 响应拦截器：401 跳登录
api.interceptors.response.use(
  res => res,
  err => {
    if (err.response?.status === 401) {
      localStorage.clear()
      window.location.href = '/login'
    }
    return Promise.reject(err)
  }
)

export const authAPI = {
  login: (data) => api.post('/auth/login', data),
  register: (data) => api.post('/auth/register', data),
  me: () => api.get('/auth/me')
}

export const healthProfileAPI = {
  getProfile: (userId) => api.get(`/health-profile/${userId}`),
  saveProfile: (data) => api.post('/health-profile', data),
  getStats: (userId) => api.get(`/health-profile/${userId}/stats`)
}

export const vitalSignsAPI = {
  getVitalSigns: (userId, params) => api.get(`/vital-signs/user/${userId}`, { params }),
  addVitalSigns: (data) => api.post('/vital-signs', data),
  deleteVitalSigns: (id, category) => api.delete(`/vital-signs/${id}`, { params: { category } })
}

export const exerciseDictAPI = {
  getList: () => api.get('/exercise-dict')
}

export const knowledgeAPI = {
  getKnowledge: () => api.get('/knowledge'),
  searchKnowledge: (keyword) => api.get('/knowledge/search', { params: { keyword } }),
  addKnowledge: (data) => api.post('/knowledge', data),
  updateKnowledge: (id, data) => api.put(`/knowledge/${id}`, data),
  deleteKnowledge: (id) => api.delete(`/knowledge/${id}`)
}

export const agentAPI = {
  analyzeProfile: (data) => api.post('/agent/analyze-profile', data),
  detectAbnormal: (data) => api.post('/agent/detect-abnormal', data),
  queryKnowledge: (data) => api.post('/agent/query-knowledge', data),
  getHealthAdvice: (data) => api.post('/agent/health-advice', data)
}

export const adminAPI = {
  getStats: () => api.get('/admin/stats'),
  getUsers: () => api.get('/admin/users'),
  getUserProfile: (userId) => api.get(`/admin/users/${userId}/profile`),
  getUserVitals: (userId, category) => api.get(`/admin/users/${userId}/vitals`, { params: { category } }),
  getUserStats: (userId) => api.get(`/admin/users/${userId}/stats`),
  getVitalsSummary: () => api.get('/admin/vitals/summary'),
  deleteUser: (userId) => api.delete(`/admin/users/${userId}`),
  getAgeDistribution: () => api.get('/admin/stats/age-distribution'),
  getCategoryDistribution: () => api.get('/admin/stats/category-distribution'),
  getVitalsTrend: () => api.get('/admin/stats/vitals-trend'),
  getAbnormalStats: () => api.get('/admin/stats/abnormal'),
  getConfig: () => api.get('/admin/config'),
  saveConfig: (data) => api.post('/admin/config', data),
}

export const adminKnowledgeAPI = {
  getAll: () => api.get('/admin/knowledge'),
  add: (data) => api.post('/admin/knowledge', data),
  update: (id, data) => api.put(`/admin/knowledge/${id}`, data),
  delete: (id) => api.delete(`/admin/knowledge/${id}`),
}

export const adminExerciseDictAPI = {
  getAll: () => api.get('/admin/exercise-dict'),
  add: (data) => api.post('/admin/exercise-dict', data),
  update: (id, data) => api.put(`/admin/exercise-dict/${id}`, data),
  delete: (id) => api.delete(`/admin/exercise-dict/${id}`)
}

export default api
