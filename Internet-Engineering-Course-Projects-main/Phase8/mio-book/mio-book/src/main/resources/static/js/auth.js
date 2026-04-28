// JWT token management
const TOKEN_KEY = 'jwt_token';

export const setToken = (token) => {
    localStorage.setItem(TOKEN_KEY, token);
};

export const getToken = () => {
    return localStorage.getItem(TOKEN_KEY);
};

export const removeToken = () => {
    localStorage.removeItem(TOKEN_KEY);
};

export const isAuthenticated = () => {
    return !!getToken();
};

// API request helper with JWT
export const apiRequest = async (url, options = {}) => {
    const token = getToken();
    const headers = {
        'Content-Type': 'application/json',
        ...(token ? { 'Authorization': `Bearer ${token}` } : {}),
        ...options.headers
    };

    try {
        const response = await fetch(url, {
            ...options,
            headers
        });

        if (response.status === 401) {
            // Token expired or invalid
            removeToken();
            window.location.href = '/login.html';
            return;
        }

        return response;
    } catch (error) {
        console.error('API request failed:', error);
        throw error;
    }
};

// Login function
export const login = async (username, password) => {
    const response = await apiRequest('/api/auth/login', {
        method: 'POST',
        body: JSON.stringify({ username, password })
    });

    if (!response.ok) {
        throw new Error('Login failed');
    }

    const data = await response.json();
    setToken(data.token);
    return data;
};

// Logout function
export const logout = async () => {
    try {
        await apiRequest('/api/auth/logout', { method: 'POST' });
    } finally {
        removeToken();
        window.location.href = '/login.html';
    }
};

// Google OAuth functions
export const initiateGoogleLogin = () => {
    const clientId = 'YOUR_GOOGLE_CLIENT_ID';
    const redirectUri = window.location.origin + '/oauth2/callback';
    const scope = 'email profile';
    
    const authUrl = `https://accounts.google.com/o/oauth2/auth?client_id=${clientId}&response_type=code&scope=${scope}&redirect_uri=${redirectUri}`;
    window.location.href = authUrl;
};

export const handleGoogleCallback = async (code) => {
    try {
        const response = await apiRequest('/api/auth/google/callback', {
            method: 'POST',
            body: JSON.stringify({ code })
        });

        if (!response.ok) {
            throw new Error('Google login failed');
        }

        const data = await response.json();
        setToken(data.token);
        window.location.href = '/index.html';
    } catch (error) {
        console.error('Google callback failed:', error);
        window.location.href = '/login.html';
    }
}; 