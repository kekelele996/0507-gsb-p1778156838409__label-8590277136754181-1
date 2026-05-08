import axios from 'axios'

export const authApi = {
  login: (data) => axios.post('/auth/login', data),
  register: (data) => axios.post('/auth/register', data)
}

export const packageApi = {
  getList: (type) => axios.get('/package/list', { params: { type } }),
  add: (data) => axios.post('/package/add', data),
  update: (data) => axios.put('/package/update', data),
  delete: (id) => axios.delete(`/package/${id}`)
}

export const poolApi = {
  getList: (status) => axios.get('/pool/list', { params: { status } }),
  getAvailable: () => axios.get('/pool/available'),
  add: (data) => axios.post('/pool/add', data),
  update: (data) => axios.put('/pool/update', data),
  delete: (id) => axios.delete(`/pool/${id}`)
}

export const phoneCardApi = {
  openCard: (data) => axios.post('/phone-card/open', data),
  cancelCard: (data) => axios.post('/phone-card/cancel', data),
  changePackage: (data) => axios.post('/phone-card/change-package', data),
  getList: () => axios.get('/phone-card/list', { params: { _t: Date.now() } })
}

export const userApi = {
  list: () => axios.get('/user/list'),
  add: (data) => axios.post('/user/add', data),
  update: (data) => axios.put('/user/update', data),
  delete: (id) => axios.delete(`/user/delete/${id}`)
}


export const broadbandApi = {
  apply: (data) => axios.post('/broadband/apply', data),
  getList: () => axios.get('/broadband/list', { params: { _t: Date.now() } })
}

export const orderApi = {
  getList: () => axios.get('/order/list'),
  updateStatus: (data) => axios.post('/order/update-status', data)
}

export const reportApi = {
  getPackageReport: (params) => axios.get('/report/package', { params }),
  getSalesReport: (params) => axios.get('/report/sales', { params }),
  getFinanceReport: (params) => axios.get('/report/finance', { params })
}
