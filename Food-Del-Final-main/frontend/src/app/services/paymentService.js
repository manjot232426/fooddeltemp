import apiClient from './apiClient';

const paymentService = {
    /**
     * Get available payment options
     * GET /api/payments/options
     * @returns {Promise<Array>} - Array of { id, name, type, enabled }
     */
    getPaymentOptions: async () => {
        const response = await apiClient.get('/payments/options');
        return response;
    },

    /**
     * Create payment
     * POST /api/payments
     * @param {Object} paymentData - { orderId, amount, paymentMethod, paymentOptionId }
     * @returns {Promise<Object>} - { id, orderId, amount, status, createdAt }
     */
    createPayment: async (paymentData) => {
        const response = await apiClient.post('/payments', paymentData);
        return response;
    },

    /**
     * Get payment by ID
     * GET /api/payments/{paymentId}
     * @param {number} paymentId
     * @returns {Promise<Object>}
     */
    getPayment: async (paymentId) => {
        const response = await apiClient.get(`/payments/${paymentId}`);
        return response;
    },

    /**
     * Get payments by order ID
     * GET /api/payments/order/{orderId}
     * @param {number} orderId
     * @returns {Promise<Array>}
     */
    getPaymentsByOrder: async (orderId) => {
        const response = await apiClient.get(`/payments/order/${orderId}`);
        return response;
    },

    /**
     * Get all payments (ADMIN only)
     * GET /api/payments
     * @returns {Promise<Array>}
     */
    getAllPayments: async () => {
        const response = await apiClient.get('/payments');
        return response;
    },
};

export default paymentService;
