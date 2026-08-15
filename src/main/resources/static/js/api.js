const API_BASE_URL = '/api/v1';

/**
 * Helper to get the auth token from local storage
 */
function getToken() {
    return localStorage.getItem('jwt_token');
}

/**
 * Generic API Fetch function
 */
async function apiFetch(endpoint, options = {}) {
    const url = `${API_BASE_URL}${endpoint}`;
    
    // Setup headers
    const headers = {
        'Content-Type': 'application/json',
        ...(options.headers || {})
    };

    // Attach JWT if available
    const token = getToken();
    if (token) {
        headers['Authorization'] = `Bearer ${token}`;
    }

    const fetchOptions = {
        ...options,
        headers
    };

    try {
        const response = await fetch(url, fetchOptions);
        const data = await response.json();
        
        // Handle 401 Unauthorized globally
        if (response.status === 401) {
            localStorage.removeItem('jwt_token');
            localStorage.removeItem('user_role');
            localStorage.removeItem('username');
            window.location.href = '/index.html';
            throw new Error('Session expired. Please login again.');
        }

        if (!response.ok) {
            throw new Error(data.message || data.error || 'API Request Failed');
        }
        
        return data.data; // Unpack our generic ApiResponse
    } catch (error) {
        console.error('API Error:', error);
        throw error;
    }
}

// Export API functions
window.api = {
    auth: {
        login: (credentials) => apiFetch('/auth/login', { method: 'POST', body: JSON.stringify(credentials) }),
        register: (details) => apiFetch('/auth/register', { method: 'POST', body: JSON.stringify(details) }),
        logout: () => apiFetch('/auth/logout', { method: 'POST' })
    },
    users: {
        getMe: () => apiFetch('/users/me'),
        updateMe: (details) => apiFetch('/users/me', { method: 'PUT', body: JSON.stringify(details) }),
        changePassword: (id, passwords) => apiFetch(`/users/${id}/change-password`, { method: 'PUT', body: JSON.stringify(passwords) }),
        getAll: (page = 0, size = 10, keyword = '') => apiFetch(`/users?page=${page}&size=${size}&keyword=${encodeURIComponent(keyword)}`),
        delete: (id) => apiFetch(`/users/${id}`, { method: 'DELETE' })
    }
};
