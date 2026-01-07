/**
 * API Configuration
 * Central configuration for API endpoints and base URLs
 */

const API_CONFIG = {
    // Base API URL - matches Spring Boot context path
    BASE_URL: '/api/v1',
    
    // Full URL for development (if needed)
    FULL_BASE_URL: window.location.origin + '/api/v1',
    
    // API Endpoints
    ENDPOINTS: {
        // Authentication
        LOGIN: '/auth/login',
        SIGNUP: '/auth/signup',
        
        // Public
        PUBLIC_DOCTORS: '/public/doctors',
        
        // Admin
        ADMIN_PATIENTS: '/admin/patients',
        ADMIN_ONBOARD_DOCTOR: '/admin/onBoardNewDoctor',
        
        // Doctor
        DOCTOR_APPOINTMENTS: '/doctors/appointments',
        
        // Patient
        PATIENT_APPOINTMENTS: '/patients/appointments',
        PATIENT_PROFILE: '/patients/profile'
    },
    
    // HTTP Headers
    HEADERS: {
        'Content-Type': 'application/json'
    }
};

// Export for use in other files
if (typeof module !== 'undefined' && module.exports) {
    module.exports = API_CONFIG;
}

