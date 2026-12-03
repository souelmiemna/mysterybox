cd import axios from 'axios';

export const TOKEN_KEY = 'mb_token';

// All requests go through this Axios instance (base URL = the Spring Boot API).
const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api',
  headers: { 'Content-Type': 'application/json' },
});

// Attach the JWT token to every request.
api.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY);
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

// If the token expired (401), log the user out and go to the login page.
api.interceptors.response.use(
  (res) => res,
  (error) => {
    const url = error.config?.url || '';
    if (error.response?.status === 401 && !url.includes('/auth/login') && localStorage.getItem(TOKEN_KEY)) {
      localStorage.removeItem(TOKEN_KEY);
      window.location.assign('/login?expired=1');
    }
    return Promise.reject(error);
  }
);

/** Extracts a readable message from an Axios error. */
export function errorMessage(error, fallback = 'Something went wrong. Please try again.') {
  if (!error.response) return 'Cannot reach the server. Is the backend running on port 8080?';
  return error.response.data?.message || fallback;
}

/** Field-level validation errors returned by the backend: { field: message } */
export function fieldErrors(error) {
  return error.response?.data?.errors || {};
}

export default api;
