import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

const api = axios.create({
    baseURL: API_BASE_URL,
    headers: {
        'Content-Type': 'application/json',
    },
});

// Add token to requests
api.interceptors.request.use((config) => {
    const token = localStorage.getItem('token');
    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
});

// Auth APIs
export const authAPI = {
    login: (data) => api.post('/auth/login', data),
    register: (data) => api.post('/auth/register', data),
};

// Route APIs
export const routeAPI = {
    getAll: () => api.get('/routes'),
    getById: (id) => api.get(`/routes/${id}`),
    search: (origin, destination) => api.get('/routes', { params: { origin, destination } }),
    create: (data) => api.post('/routes', data),
    update: (id, data) => api.put(`/routes/${id}`, data),
    delete: (id) => api.delete(`/routes/${id}`),
};

// Report APIs
export const reportAPI = {
    getAll: () => api.get('/reports'),
    getByRoute: (routeId) => api.get('/reports', { params: { routeId } }),
    getMyReports: () => api.get('/reports/my'),
    submit: (data) => api.post('/reports', data),
    updateStatus: (id, status) => api.put(`/reports/${id}/status`, null, { params: { status } }),
    delete: (id) => api.delete(`/reports/${id}`),
};

// Driver APIs
export const driverAPI = {
    register: (data) => api.post('/drivers/register', data),
    getMyProfile: () => api.get('/drivers/me'),
    getApproved: () => api.get('/drivers/approved'),
    getAll: (status) => api.get('/drivers', { params: status ? { status } : {} }),
    updateStatus: (id, status) => api.put(`/drivers/${id}/status`, null, { params: { status } }),
};

export default api;
