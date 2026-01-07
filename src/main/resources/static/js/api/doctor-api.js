/**
 * Doctor API
 * Handles doctor-related API calls (requires DOCTOR or ADMIN role)
 */

class DoctorAPI {
    constructor() {
        this.baseUrl = API_CONFIG.BASE_URL;
    }

    /**
     * Get all appointments for the logged-in doctor
     * @returns {Promise<Array>} List of appointments
     */
    async getAppointments() {
        const url = `${this.baseUrl}${API_CONFIG.ENDPOINTS.DOCTOR_APPOINTMENTS}`;
        
        const response = await Helpers.apiRequest(url, {
            method: 'GET',
            headers: authService.getAuthHeaders()
        });

        return response;
    }
} 

// Create singleton instance
const doctorAPI = new DoctorAPI();

// Export for use in other files
if (typeof window !== 'undefined') {
    window.doctorAPI = doctorAPI;
}

