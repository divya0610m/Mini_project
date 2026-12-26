import api from './client';

export const authApi = {
  register: (data) => api.post('/auth/register', data).then(r => r.data),
  login: (data) => api.post('/auth/login', data).then(r => r.data),
  getMe: () => api.get('/auth/me').then(r => r.data),
  updateProfile: (data) => api.put('/auth/profile', data).then(r => r.data),
};

export const donationApi = {
  create: (data) => api.post('/donations', data).then(r => r.data),
  search: (params) => api.get('/donations', { params }).then(r => r.data),
  getMy: () => api.get('/donations/my').then(r => r.data),
  getById: (id) => api.get(`/donations/${id}`).then(r => r.data),
  update: (id, data) => api.put(`/donations/${id}`, data).then(r => r.data),
  cancel: (id) => api.post(`/donations/${id}/cancel`).then(r => r.data),
  getMatches: (id) => api.get(`/donations/${id}/matches`).then(r => r.data),
  suggestVolunteer: (id) => api.get(`/donations/${id}/suggest-volunteer`).then(r => r.data),
};

export const requestApi = {
  submit: (data) => api.post('/requests', data).then(r => r.data),
  accept: (id) => api.post(`/requests/${id}/accept`).then(r => r.data),
  decline: (id) => api.post(`/requests/${id}/decline`).then(r => r.data),
  getMy: () => api.get('/requests/my').then(r => r.data),
  getForDonation: (donationId) => api.get(`/requests/donation/${donationId}`).then(r => r.data),
  markSeen: (id) => api.patch(`/requests/${id}/seen`).then(r => r.data),
};

export const taskApi = {
  getAvailable: () => api.get('/tasks/available').then(r => r.data),
  getMy: () => api.get('/tasks/my').then(r => r.data),
  claim: (donationId) => api.post(`/tasks/claim/${donationId}`).then(r => r.data),
  assign: (donationId, volunteerId) => api.post(`/tasks/assign?donationId=${donationId}&volunteerId=${volunteerId}`).then(r => r.data),
  markPickedUp: (id, data) => api.post(`/tasks/${id}/pickup`, data).then(r => r.data),
  markDelivered: (id, data) => api.post(`/tasks/${id}/deliver`, data).then(r => r.data),
};

export const feedbackApi = {
  submit: (data) => api.post('/feedback', data).then(r => r.data),
  getForUser: (userId) => api.get(`/feedback/user/${userId}`).then(r => r.data),
  getAverage: (userId) => api.get(`/feedback/user/${userId}/average`).then(r => r.data),
};

export const notificationApi = {
  getAll: () => api.get('/notifications').then(r => r.data),
  getUnreadCount: () => api.get('/notifications/unread-count').then(r => r.data),
  markRead: (id) => api.put(`/notifications/${id}/read`),
  markAllRead: () => api.put('/notifications/read-all'),
};

export const adminApi = {
  getAnalytics: () => api.get('/admin/analytics').then(r => r.data),
  getUsers: (params) => api.get('/admin/users', { params }).then(r => r.data),
  verifyUser: (id, approve) => api.post(`/admin/users/${id}/verify?approve=${approve}`).then(r => r.data),
};

export const impactApi = {
  getGlobalSummary: () => api.get('/impact/summary').then(r => r.data),
  getMyImpact: () => api.get('/impact/my').then(r => r.data),
};
