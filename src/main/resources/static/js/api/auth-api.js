/**
 * Authentication API
 * Handles all authentication-related API calls
 */

class AuthAPI {
    constructor() {
        this.baseUrl = API_CONFIG.BASE_URL;
    }

    /**
     * Login user
     * @param {string} username - Username
     * @param {string} password - Password
     * @returns {Promise<Object>} Login response with token
     */
    async login(username, password) {
        const url = `${this.baseUrl}${API_CONFIG.ENDPOINTS.LOGIN}`;
        
        const response = await Helpers.apiRequest(url, {
            method: 'POST',
            headers: API_CONFIG.HEADERS,
            body: JSON.stringify({ username, password })
        });

        return response;
    }

    /**
     * Signup new user
     * @param {Object} signupData - Signup data
     * @returns {Promise<Object>} Signup response
     */
    async signup(signupData) {
        const url = `${this.baseUrl}${API_CONFIG.ENDPOINTS.SIGNUP}`;
        
        const response = await Helpers.apiRequest(url, {
            method: 'POST',
            headers: API_CONFIG.HEADERS,
            body: JSON.stringify(signupData)
        });

        return response;
    }
}

// Create singleton instance
const authAPI = new AuthAPI();

// Export for use in other files
if (typeof window !== 'undefined') {
    window.authAPI = authAPI;
}

