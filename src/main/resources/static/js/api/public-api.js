/**
 * Public API
 * Handles public endpoints that don't require authentication
 */

class PublicAPI { 
    constructor() {
        this.baseUrl = API_CONFIG.BASE_URL;
    }

    /**
     * Get all doctors (public endpoint)
     * @returns {Promise<Array>} List of doctors
     */
    async getAllDoctors() {
        const url = `${this.baseUrl}${API_CONFIG.ENDPOINTS.PUBLIC_DOCTORS}`;
        
        const response = await Helpers.apiRequest(url, {
            method: 'GET',
            headers: API_CONFIG.HEADERS
        });

        return response;
    }
}

// Create singleton instance
const publicAPI = new PublicAPI();

// Export for use in other files
if (typeof window !== 'undefined') {
    window.publicAPI = publicAPI;
}

