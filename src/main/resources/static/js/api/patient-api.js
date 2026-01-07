/**
 * Patient API
 * Handles patient-related API calls (requires authentication)
 */

class PatientAPI {
    constructor() {
        this.baseUrl = API_CONFIG.BASE_URL;
    }

    /**
     * Create new appointment
     * @param {Object} appointmentData - Appointment data
     * @returns {Promise<Object>} Created appointment response
     */
    async createAppointment(appointmentData) {
        const url = `${this.baseUrl}${API_CONFIG.ENDPOINTS.PATIENT_APPOINTMENTS}`;
        
        const response = await Helpers.apiRequest(url, {
            method: 'POST',
            headers: authService.getAuthHeaders(),
            body: JSON.stringify(appointmentData)
        });

        return response;
    }

    /**
     * Get patient profile
     * @returns {Promise<Object>} Patient profile data
     */
    async getProfile() {
        const url = `${this.baseUrl}${API_CONFIG.ENDPOINTS.PATIENT_PROFILE}`;
        
        const response = await Helpers.apiRequest(url, {
            method: 'GET',
            headers: authService.getAuthHeaders()
        });

        return response;
    }
}

// Create singleton instance
const patientAPI = new PatientAPI();

// Export for use in other files
if (typeof window !== 'undefined') {
    window.patientAPI = patientAPI;
}

