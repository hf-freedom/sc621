import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:8002/api',
  timeout: 10000
})

export const orderApi = {
  getAll: () => api.get('/orders'),
  getById: (id) => api.get(`/orders/${id}`),
  create: (data) => api.post('/orders', data),
  accept: (orderId, riderId) => api.post(`/orders/${orderId}/accept`, { riderId }),
  pickup: (orderId) => api.post(`/orders/${orderId}/pickup`),
  deliver: (orderId) => api.post(`/orders/${orderId}/deliver`),
  cancel: (orderId, reason) => api.post(`/orders/${orderId}/cancel`, { reason }),
  handleAbnormal: (orderId, reason, responsibleParty) => 
    api.post(`/orders/${orderId}/abnormal`, { reason, responsibleParty })
}

export const riderApi = {
  getAll: () => api.get('/riders')
}

export const merchantApi = {
  getAll: () => api.get('/merchants')
}

export const statisticsApi = {
  get: () => api.get('/statistics')
}

export default api
