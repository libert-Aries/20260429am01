import request from '../utils/request'

export const categoryApi = {
  getTree: () => request.get('/category/tree'),
  getList: () => request.get('/category/list'),
  getById: (id) => request.get(`/category/${id}`),
  save: (data) => request.post('/category', data),
  update: (data) => request.put('/category', data),
  delete: (id) => request.delete(`/category/${id}`)
}

export const drugApi = {
  getPage: (data) => request.post('/drug/page', data),
  getList: () => request.get('/drug/list'),
  getById: (id) => request.get(`/drug/${id}`),
  save: (data) => request.post('/drug', data),
  update: (data) => request.put('/drug', data),
  delete: (id) => request.delete(`/drug/${id}`),
  getByCategory: (categoryId) => request.get(`/drug/category/${categoryId}`)
}

export const supplierApi = {
  getPage: (data) => request.post('/supplier/page', data),
  getList: () => request.get('/supplier/list'),
  getById: (id) => request.get(`/supplier/${id}`),
  save: (data) => request.post('/supplier', data),
  update: (data) => request.put('/supplier', data),
  delete: (id) => request.delete(`/supplier/${id}`)
}

export const warehouseApi = {
  getPage: (data) => request.post('/warehouse/page', data),
  getList: () => request.get('/warehouse/list'),
  getById: (id) => request.get(`/warehouse/${id}`),
  save: (data) => request.post('/warehouse', data),
  update: (data) => request.put('/warehouse', data),
  delete: (id) => request.delete(`/warehouse/${id}`)
}

export const inboundApi = {
  getPage: (data) => request.post('/inbound/page', data),
  getById: (id) => request.get(`/inbound/${id}`),
  save: (data) => request.post('/inbound', data),
  cancel: (id) => request.put(`/inbound/cancel/${id}`)
}

export const outboundApi = {
  getPage: (data) => request.post('/outbound/page', data),
  getById: (id) => request.get(`/outbound/${id}`),
  save: (data) => request.post('/outbound', data),
  cancel: (id) => request.put(`/outbound/cancel/${id}`)
}

export const deliveryApi = {
  getPage: (data) => request.post('/delivery/page', data),
  getById: (id) => request.get(`/delivery/${id}`),
  create: (data) => request.post('/delivery', data),
  start: (data) => request.put('/delivery/start', data),
  receive: (data) => request.put('/delivery/receive', data),
  cancel: (id) => request.put(`/delivery/cancel/${id}`)
}

export const inventoryApi = {
  getPage: (data) => request.post('/inventory/page', data),
  getByDrugId: (drugId) => request.get(`/inventory/drug/${drugId}`),
  getLowStock: () => request.get('/inventory/low-stock'),
  getExpiringSoon: () => request.get('/inventory/expiring-soon'),
  updateThreshold: (data) => request.put('/inventory/threshold', data)
}
