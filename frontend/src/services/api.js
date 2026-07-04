import axios from 'axios'

const api = axios.create({
  baseURL: '/api'
})

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && error.response.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export const authApi = {
  register: (data) => api.post('/auth/register', data),
  login: (data) => api.post('/auth/login', data),
  logout: () => api.post('/auth/logout')
}

export const userApi = {
  getProfile: () => api.get('/user/profile'),
  updateProfile: (data) => api.put('/user/profile', data)
}

export const reviewApi = {
  analyze: (data) => api.post('/review/analyze', data),
  upload: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return api.post('/review/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  history: () => api.get('/review/history'),
  getOne: (id) => api.get(`/review/${id}`)
}

export default api
