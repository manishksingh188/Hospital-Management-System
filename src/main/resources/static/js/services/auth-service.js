/**
 * Authentication Service
 * Handles JWT token storage, retrieval, and authentication state management
 */

class AuthService {
    constructor() {
        this.TOKEN_KEY = 'jwt_token';
        this.USER_KEY = 'user_data';
    }

    /**
     * Store JWT token in localStorage
     * @param {string} token - JWT token
     */
    setToken(token) {
        if (token) {
            localStorage.setItem(this.TOKEN_KEY, token);
        }
    }

    /**
     * Get JWT token from localStorage
     * @returns {string|null} JWT token or null
     */
    getToken() {
        return localStorage.getItem(this.TOKEN_KEY);
    }

    /**
     * Remove JWT token from localStorage
     */
    removeToken() {
        localStorage.removeItem(this.TOKEN_KEY);
        localStorage.removeItem(this.USER_KEY);
    }

    /**
     * Check if user is authenticated
     * @returns {boolean} True if token exists
     */
    isAuthenticated() {
        return this.getToken() !== null;
    }

    /**
     * Get authorization header for API requests
     * @returns {Object} Headers object with Authorization header
     */
    getAuthHeaders() {
        const token = this.getToken();
        if (token) {
            return {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            };
        }
        return {
            'Content-Type': 'application/json'
        };
    }

    /**
     * Store user data
     * @param {Object} userData - User information
     */
    setUserData(userData) {
        if (userData) {
            localStorage.setItem(this.USER_KEY, JSON.stringify(userData));
        }
    }

    /**
     * Get user data from localStorage
     * @returns {Object|null} User data or null
     */
    getUserData() {
        const userData = localStorage.getItem(this.USER_KEY);
        return userData ? JSON.parse(userData) : null;
    }

    /**
     * Get user role
     * @returns {string|null} User role or null
     */
    getUserRole() {
        const userData = this.getUserData();
        return this.extractPrimaryRole(userData);
    }

    /**
     * Logout user - clear all auth data
     */
    logout() {
        this.removeToken();
        window.location.href = '/pages/auth/login.html';
    }

    /**
     * Check if user has specific role
     * @param {string} role - Role to check (ADMIN, DOCTOR, PATIENT)
     * @returns {boolean} True if user has the role
     */
    hasRole(role) {
        const userData = this.getUserData();
        if (!userData) {
            return false;
        }

        if (Array.isArray(userData.roles)) {
            return userData.roles.includes(role);
        }

        return userData.role === role;
    }

    /**
     * Redirect to login if not authenticated
     */
    requireAuth() {
        if (!this.isAuthenticated()) {
            window.location.href = '/pages/auth/login.html';
            return false;
        }
        return true;
    }

    /**
     * Redirect based on user role
     */
    redirectByRole() {
        const role = this.getUserRole();
        if (!role) {
            window.location.href = '/pages/auth/login.html';
            return;
        }

        const roleRoutes = {
            'ADMIN': '/pages/admin/dashboard.html',
            'DOCTOR': '/pages/doctor/dashboard.html',
            'PATIENT': '/pages/patient/dashboard.html'
        };

        const route = roleRoutes[role];
        if (route) {
            window.location.href = route;
        } else {
            window.location.href = '/index.html';
        }
    }

    /**
     * Extract the primary role from stored user data
     * @param {Object} userData
     * @returns {string|null}
     */
    extractPrimaryRole(userData) {
        if (!userData) {
            return null;
        }

        if (Array.isArray(userData.roles) && userData.roles.length > 0) {
            return userData.roles[0];
        }

        return userData.role || null;
    }
}

// Create singleton instance
const authService = new AuthService();

// Export for use in other files
if (typeof window !== 'undefined') {
    window.authService = authService;
}

