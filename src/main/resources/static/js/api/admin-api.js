/**
 * Admin API
 * Handles admin-related API calls (requires ADMIN role)
 */

class AdminAPI {
    constructor() {
        this.baseUrl = API_CONFIG.BASE_URL;
    }

    /**
     * Get all patients with pagination
     * @param {number} page - Page number (default: 0)
     * @param {number} size - Page size (default: 10)
     * @returns {Promise<Array>} List of patients
     */
    async getAllPatients(page = 0, size = 10) {
        const url = `${this.baseUrl}${API_CONFIG.ENDPOINTS.ADMIN_PATIENTS}?page=${page}&size=${size}`;
        
        const response = await Helpers.apiRequest(url, {
            method: 'GET',
            headers: authService.getAuthHeaders()
        });

        return response;
    }

    /**
     * Onboard new doctor
     * @param {Object} doctorData - Doctor data
     * @returns {Promise<Object>} Created doctor response
     */
    async onboardDoctor(doctorData) {
        const url = `${this.baseUrl}${API_CONFIG.ENDPOINTS.ADMIN_ONBOARD_DOCTOR}`;
        
        const response = await Helpers.apiRequest(url, {
            method: 'POST',
            headers: authService.getAuthHeaders(),
            body: JSON.stringify(doctorData)
        });

        return response;
    }
}

// Create singleton instance
const adminAPI = new AdminAPI();

// Export for use in other files
if (typeof window !== 'undefined') {
    window.adminAPI = adminAPI;
}

