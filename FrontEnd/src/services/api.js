import axios from 'axios';
import { toast } from 'react-toastify';

// Base URL - Update this to match your Spring Boot backend
const BASE_URL = process.env.REACT_APP_API_URL || 'http://192.168.181.83:8080/api';

// Create axios instance
const api = axios.create({
  baseURL: BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor to add auth token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
      console.log('API Request with token:', config.url, 'Token:', token.substring(0, 20) + '...');
    } else {
      console.log('API Request without token:', config.url);
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor for error handling
api.interceptors.response.use(
  (response) => response,
  (error) => {
    console.log('API Error:', error.response?.status, error.response?.data, error.config?.url);
    
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      window.location.href = '/login';
    }
    
    const message = error.response?.data?.message || 'An error occurred';
    if (error.response?.status >= 500) {
      toast.error('Server error. Please try again later.');
    } else if (error.response?.status !== 401) {
      toast.error(message);
    }
    
    return Promise.reject(error);
  }
);

// Auth API
export const authAPI = {
  login: (credentials) => api.post('/auth/login', credentials),
  register: (userData) => api.post('/auth/register', userData),
  getProfile: () => api.get('/auth/profile'),
  updateProfile: (userData) => api.put('/auth/profile', userData),
  logout: () => api.post('/auth/logout'),
};

// Products API
export const productsAPI = {
  getAll: (params) => api.get('/products', { params }),
  getById: (id) => api.get(`/products/${id}`),
  create: (productData) => api.post('/products', productData),
  update: (id, productData) => api.put(`/products/${id}`, productData),
  delete: (id) => api.delete(`/products/${id}`),
  getByCategory: (category) => api.get(`/products/category/${category}`),
  search: (query) => api.get(`/products/search?q=${query}`),
};

// Product Requests API
export const requestsAPI = {
  getAll: (params) => api.get('/requests', { params }),
  getById: (id) => api.get(`/requests/${id}`),
  create: (requestData) => api.post('/requests', requestData),
  update: (id, requestData) => api.put(`/requests/${id}`, requestData),
  delete: (id) => api.delete(`/requests/${id}`),
  getUserRequests: () => api.get('/requests/user'),
  updateStatus: (id, status) => api.patch(`/requests/${id}/status`, { status }),
};

// Bookings API
export const bookingsAPI = {
  getAll: (params) => api.get('/bookings', { params }),
  getById: (id) => api.get(`/bookings/${id}`),
  create: (bookingData) => api.post('/bookings', bookingData),
  update: (id, bookingData) => api.put(`/bookings/${id}`, bookingData),
  delete: (id) => api.delete(`/bookings/${id}`),
  getUserBookings: () => api.get('/bookings/user'),
  updateStatus: (id, status) => api.patch(`/bookings/${id}/status`, { status }),
};

// Repair Services API
export const repairAPI = {
  getAll: (params) => api.get('/repairs', { params }),
  getById: (id) => api.get(`/repairs/${id}`),
  create: (repairData) => api.post('/repairs', repairData),
  update: (id, repairData) => api.put(`/repairs/${id}`, repairData),
  delete: (id) => api.delete(`/repairs/${id}`),
  getUserRepairs: () => api.get('/repairs/user'),
  updateStatus: (id, status) => api.patch(`/repairs/${id}/status`, { status }),
};

// Notifications API
export const notificationsAPI = {
  getAll: (params) => api.get('/notifications', { params }),
  getById: (id) => api.get(`/notifications/${id}`),
  create: (notificationData) => api.post('/notifications', notificationData),
  update: (id, notificationData) => api.put(`/notifications/${id}`, notificationData),
  delete: (id) => api.delete(`/notifications/${id}`),
  getUserNotifications: () => api.get('/notifications/user'),
  getUnreadNotifications: () => api.get('/notifications/unread'),
  getUnreadCount: () => api.get('/notifications/unread/count'),
  markAsRead: (id) => api.patch(`/notifications/${id}/read`),
  markAllAsRead: () => api.patch('/notifications/read-all'),
};

// Categories API
export const categoriesAPI = {
  // Public endpoints
  getAll: () => api.get('/categories'),
  getById: (id) => api.get(`/categories/${id}`),
  checkName: (name) => api.get('/categories/check-name', { params: { name } }),
  
  // Admin endpoints
  getAllAdmin: () => api.get('/categories/admin/all'),
  create: (categoryData) => api.post('/categories/admin', categoryData),
  update: (id, categoryData) => api.put(`/categories/admin/${id}`, categoryData),
  delete: (id) => api.delete(`/categories/admin/${id}`),
  toggleStatus: (id) => api.patch(`/categories/admin/${id}/toggle-status`),
  updateSortOrder: (id, sortOrder) => api.patch(`/categories/admin/${id}/sort-order`, { sortOrder }),
  getWithCounts: () => api.get('/categories/admin/with-counts'),
};

export default api;
