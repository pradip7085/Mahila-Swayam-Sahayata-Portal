import api from './api';

export const authService = {
  login: (payload) => api.post('/auth/login', payload).then((r) => r.data.data),
  registerCustomer: (payload) => api.post('/auth/register', payload).then((r) => r.data.data),
  registerShg: (payload) => api.post('/shg/register', payload).then((r) => r.data.data),
  logout: () => api.post('/auth/logout').then((r) => r.data),
  forgotPassword: (email) => api.post('/auth/forgot-password', { email }).then((r) => r.data),
  resetPassword: (payload) => api.post('/auth/reset-password', payload).then((r) => r.data)
};

export const catalogService = {
  getProducts: (params) => api.get('/products', { params }).then((r) => r.data.data),
  getProductById: (id) => api.get(`/products/${id}`).then((r) => r.data.data),
  getCategories: () => api.get('/categories').then((r) => r.data.data),
  getShgDirectory: (district) =>
    api.get('/shgs/directory', { params: district ? { district } : {} }).then((r) => r.data.data),
  getPublicShg: (id) => api.get(`/shgs/directory/${id}`).then((r) => r.data.data),
  getReviews: (productId) => api.get(`/reviews/product/${productId}`).then((r) => r.data.data),
  submitReview: (productId, payload) =>
    api.post(`/reviews/product/${productId}`, payload).then((r) => r.data.data)
};

export const customerService = {
  getProfile: () => api.get('/customers/profile').then((r) => r.data.data),
  updateProfile: (payload) => api.put('/customers/profile', payload).then((r) => r.data.data),
  getAddresses: () => api.get('/customers/addresses').then((r) => r.data.data),
  addAddress: (payload) => api.post('/customers/addresses', payload).then((r) => r.data.data),
  updateAddress: (id, payload) => api.put(`/customers/addresses/${id}`, payload).then((r) => r.data.data),
  deleteAddress: (id) => api.delete(`/customers/addresses/${id}`).then((r) => r.data)
};

export const cartService = {
  getCart: () => api.get('/cart').then((r) => r.data.data),
  addItem: (productId, quantity = 1) =>
    api.post('/cart/items', { productId, quantity }).then((r) => r.data.data),
  updateQuantity: (itemId, quantity) =>
    api.put(`/cart/items/${itemId}`, { quantity }).then((r) => r.data.data),
  removeItem: (itemId) => api.delete(`/cart/items/${itemId}`).then((r) => r.data.data),
  clearCart: () => api.delete('/cart').then((r) => r.data)
};

export const orderService = {
  placeOrder: (payload) => api.post('/orders', payload).then((r) => r.data.data),
  getMyOrders: () => api.get('/orders/my-orders').then((r) => r.data.data),
  getOrderById: (id) => api.get(`/orders/${id}`).then((r) => r.data.data),
  trackByNumber: (orderNumber) => api.get(`/orders/track/${orderNumber}`).then((r) => r.data.data),
  cancelOrder: (id, reason) => api.put(`/orders/${id}/cancel`, { reason }).then((r) => r.data.data),
  verifyPayment: (id, payload) => api.post(`/orders/${id}/verify-payment`, payload).then((r) => r.data.data)
};

export const shgService = {
  getDashboard: () => api.get('/shg/dashboard').then((r) => r.data.data),
  getProfile: () => api.get('/shg/profile').then((r) => r.data.data),
  updateProfile: (payload) => api.put('/shg/profile', payload).then((r) => r.data.data),
  getMembers: () => api.get('/shg/members').then((r) => r.data.data),
  addMember: (payload) => api.post('/shg/members', payload).then((r) => r.data.data),
  updateMember: (id, payload) => api.put(`/shg/members/${id}`, payload).then((r) => r.data.data),
  removeMember: (id) => api.delete(`/shg/members/${id}`).then((r) => r.data),
  getProducts: () => api.get('/shg/products').then((r) => r.data.data),
  createProduct: (payload) => api.post('/shg/products', payload).then((r) => r.data.data),
  updateProduct: (id, payload) => api.put(`/shg/products/${id}`, payload).then((r) => r.data.data),
  deleteProduct: (id) => api.delete(`/shg/products/${id}`).then((r) => r.data),
  uploadProductImages: (productId, files) => {
    const formData = new FormData();
    Array.from(files).forEach((f) => formData.append('files', f));
    return api
      .post(`/shg/products/${productId}/images`, formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      })
      .then((r) => r.data.data);
  },
  uploadAsset: (file, type = 'logo') => {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('type', type);
    return api
      .post('/shg/upload', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      })
      .then((r) => r.data.data);
  },
  getOrders: () => api.get('/shg/orders').then((r) => r.data.data),
  updateOrderStatus: (orderId, status, reason) =>
    api.put(`/shg/orders/${orderId}/status`, { status, reason }).then((r) => r.data.data)
};

export const adminService = {
  getDashboard: () => api.get('/admin/dashboard').then((r) => r.data.data),
  getUsers: () => api.get('/admin/users').then((r) => r.data.data),
  toggleUserStatus: (id, active) => api.put(`/admin/users/${id}/status`, { active }).then((r) => r.data.data),
  getShgs: (status) => api.get('/admin/shgs', { params: status ? { status } : {} }).then((r) => r.data.data),
  approveShg: (id) => api.put(`/admin/shgs/${id}/approve`).then((r) => r.data.data),
  rejectShg: (id, reason) => api.put(`/admin/shgs/${id}/reject`, { reason }).then((r) => r.data.data),
  suspendShg: (id, reason) => api.put(`/admin/shgs/${id}/suspend`, { reason }).then((r) => r.data.data),
  getProducts: (status) =>
    api.get('/admin/products', { params: status ? { status } : {} }).then((r) => r.data.data),
  approveProduct: (id) => api.put(`/admin/products/${id}/approve`).then((r) => r.data.data),
  rejectProduct: (id, reason) => api.put(`/admin/products/${id}/reject`, { reason }).then((r) => r.data.data),
  getCategories: () => api.get('/admin/categories').then((r) => r.data.data),
  createCategory: (payload) => api.post('/admin/categories', payload).then((r) => r.data.data),
  updateCategory: (id, payload) => api.put(`/admin/categories/${id}`, payload).then((r) => r.data.data),
  getOrders: () => api.get('/admin/orders').then((r) => r.data.data),
  getTransactions: () => api.get('/admin/transactions').then((r) => r.data.data)
};

export const notificationService = {
  getNotifications: () => api.get('/notifications').then((r) => r.data.data),
  getUnreadCount: () => api.get('/notifications/unread-count').then((r) => r.data.data.count),
  markAsRead: (id) => api.put(`/notifications/${id}/read`).then((r) => r.data)
};
