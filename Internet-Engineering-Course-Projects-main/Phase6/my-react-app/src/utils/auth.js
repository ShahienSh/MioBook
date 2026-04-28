import axios from 'axios';

// Base URL for API requests
const API_BASE_URL = 'http://127.0.0.1:8080/api';

// Configure axios defaults
axios.defaults.withCredentials = true;

// Storage key for auth token
const TOKEN_KEY = 'authToken';

// Create a custom axios instance with interceptors
const authAxios = axios.create({
  baseURL: API_BASE_URL
});

// Add request interceptor to attach the token to every request
authAxios.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem(TOKEN_KEY);
    if (token) {
      // The server expects just the token without 'Bearer ' prefix
      config.headers.Authorization = token;
      console.log('Auth: Added token to request');
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Auth helper functions
const auth = {
  // Login user and store token
  login: async (username, password) => {
    try {
      const response = await authAxios.post('/users/login', { username, password });
      const data = response.data;
      
      if (data.success === "true" && data.data && data.data.token) {
        // Store token in localStorage
        localStorage.setItem(TOKEN_KEY, data.data.token);
        // Store username for convenience
        localStorage.setItem('username', username);
        
        console.log('Auth: Login successful, token stored');
        return { success: true, user: data.data.user };
      } else {
        console.error('Auth: Login failed - No token in response');
        return { success: false, message: data.message || 'Login failed' };
      }
    } catch (error) {
      console.error('Auth: Login error', error);
      return { 
        success: false, 
        message: error.response?.data?.message || 'Login request failed' 
      };
    }
  },
  
  // Logout user
  logout: () => {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem('username');
    // Make logout request to server as well
    authAxios.post('/users/logout').catch(err => {
      console.warn('Auth: Logout request failed, but token was removed locally');
    });
    console.log('Auth: User logged out');
  },
  
  // Check if user is authenticated
  isAuthenticated: () => {
    return localStorage.getItem(TOKEN_KEY) !== null;
  },
  
  // Get current auth token
  getToken: () => {
    return localStorage.getItem(TOKEN_KEY);
  },
  
  // Get current user profile
  getCurrentUser: async () => {
    try {
      if (!auth.isAuthenticated()) {
        return null;
      }
      
      const response = await authAxios.get('/users/auth');
      if (response.data.success === "true") {
        return response.data.data;
      }
      return null;
    } catch (error) {
      console.error('Auth: Failed to get current user', error);
      return null;
    }
  },
  
  // Get user cart
  getUserCart: async () => {
    try {
      const response = await authAxios.get('/orders/cart');
      return response.data;
    } catch (error) {
      console.error('Auth: Failed to get user cart', error);
      return { success: false, message: 'Failed to load cart' };
    }
  },
  
  // Add product to cart
  addToCart: async (bookId, quantity = 1) => {
    try {
      const response = await authAxios.post('/orders/cart', { bookId, quantity });
      return response.data;
    } catch (error) {
      console.error('Auth: Failed to add to cart', error);
      return { success: false, message: 'Failed to add item to cart' };
    }
  },
  
  // API wrapper
  api: authAxios
};

export default auth; 