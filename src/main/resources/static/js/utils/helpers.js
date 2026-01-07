/**
 * Helper Utilities
 * Common utility functions used across the application
 */

const Helpers = { 
    /**
     * Show toast notification
     * @param {string} message - Message to display
     * @param {string} type - Type: 'success', 'error', 'info', 'warning'
     * @param {number} duration - Duration in milliseconds (default: 3000)
     */
    showToast(message, type = 'info', duration = 3000) {
        // Remove existing toasts
        const existingToasts = document.querySelectorAll('.toast');
        existingToasts.forEach(toast => toast.remove());

        // Create toast element
        const toast = document.createElement('div');
        toast.className = `toast toast-${type}`;
        toast.textContent = message;

        // Add to page
        document.body.appendChild(toast);

        // Show toast
        setTimeout(() => {
            toast.classList.add('show');
        }, 10);

        // Remove toast after duration
        setTimeout(() => {
            toast.classList.remove('show');
            setTimeout(() => toast.remove(), 300);
        }, duration);
    },

    /**
     * Show loading spinner
     * @param {HTMLElement} element - Element to show spinner in
     */
    showLoading(element) {
        if (!element) return;
        element.innerHTML = '<div class="spinner"></div>';
    },

    /**
     * Hide loading spinner
     * @param {HTMLElement} element - Element to hide spinner in
     */
    hideLoading(element) {
        if (!element) return;
        // Remove spinner if exists
        const spinner = element.querySelector('.spinner');
        if (spinner) {
            spinner.remove();
        }
    },

    /**
     * Format date to readable string
     * @param {string|Date} date - Date to format
     * @returns {string} Formatted date string
     */
    formatDate(date) {
        if (!date) return '';
        const d = new Date(date);
        return d.toLocaleDateString('en-US', {
            year: 'numeric',
            month: 'long',
            day: 'numeric'
        });
    },

    /**
     * Format datetime to readable string
     * @param {string|Date} date - Date to format
     * @returns {string} Formatted datetime string
     */
    formatDateTime(date) {
        if (!date) return '';
        const d = new Date(date);
        return d.toLocaleString('en-US', {
            year: 'numeric',
            month: 'long',
            day: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        });
    },

    /**
     * Debounce function
     * @param {Function} func - Function to debounce
     * @param {number} wait - Wait time in milliseconds
     * @returns {Function} Debounced function
     */
    debounce(func, wait) {
        let timeout;
        return function executedFunction(...args) {
            const later = () => {
                clearTimeout(timeout);
                func(...args);
            };
            clearTimeout(timeout);
            timeout = setTimeout(later, wait);
        };
    },

    /**
     * Handle API errors
     * @param {Error} error - Error object
     * @param {string} defaultMessage - Default error message
     */
    handleError(error, defaultMessage = 'An error occurred') {
        console.error('Error:', error);
        
        let message = defaultMessage;
        
        if (error.response) {
            // Server responded with error status
            const data = error.response.data || error.response;
            message = data.message || data.error || defaultMessage;
        } else if (error.message) {
            message = error.message;
        }

        this.showToast(message, 'error');
    },

    /**
     * Make API request with error handling
     * @param {string} url - API endpoint
     * @param {Object} options - Fetch options
     * @returns {Promise} Promise with response data
     */
    async apiRequest(url, options = {}) {
        try {
            const response = await fetch(url, options);
            
            // Handle non-JSON responses
            const contentType = response.headers.get('content-type');
            if (!contentType || !contentType.includes('application/json')) {
                if (!response.ok) {
                    throw new Error(`HTTP error! status: ${response.status}`);
                }
                return await response.text();
            }

            const data = await response.json();

            if (!response.ok) {
                const error = new Error(data.message || 'Request failed');
                error.response = { data, status: response.status };
                throw error;
            } 

            return data;
        } catch (error) {
            // Handle network errors
            if (error.name === 'TypeError' && error.message.includes('fetch')) {
                throw new Error('Network error. Please check your connection.');
            }
            throw error;
        }
    }
}; 

// Export for use in other files
if (typeof window !== 'undefined') {
    window.Helpers = Helpers;
}

