import apiClient from './apiClient';

const deliveryService = {
    /**
     * Get all deliveries
     * GET /api/deliveries
     * @returns {Promise<Array>}
     */
    getAll: async () => {
        const response = await apiClient.get('/deliveries');
        return response;
    },

    /**
     * Get delivery by ID
     * GET /api/deliveries/{id}
     * @param {number} deliveryId
     * @returns {Promise<Object>}
     */
    getById: async (deliveryId) => {
        const response = await apiClient.get(`/deliveries/${deliveryId}`);
        return response;
    },

    /**
     * Get delivery by order ID
     * GET /api/deliveries/order/{orderId}
     * @param {number} orderId
     * @returns {Promise<Object>}
     */
    getByOrderId: async (orderId) => {
        const response = await apiClient.get(`/deliveries/order/${orderId}`);
        return response;
    },

    /**
     * Get deliveries by agent ID
     * GET /api/deliveries/agent/{agentId}
     * @param {number} agentId
     * @returns {Promise<Array>}
     */
    getByAgentId: async (agentId) => {
        const response = await apiClient.get(`/deliveries/agent/${agentId}`);
        return response;
    },

    /**
     * Assign delivery to agent
     * POST /api/deliveries/assign
     * @param {Object} deliveryData - { orderId, pickupAddress, deliveryAddress, deliveryNotes }
     * @returns {Promise<Object>}
     */
    assign: async (deliveryData) => {
        const response = await apiClient.post('/deliveries/assign', deliveryData);
        return response;
    },

    /**
     * Update delivery status
     * PUT /api/deliveries/{id}/status
     * @param {number} deliveryId
     * @param {string} status - ASSIGNED, PICKED_UP, IN_TRANSIT, DELIVERED, CANCELLED
     * @returns {Promise<Object>}
     */
    updateStatus: async (deliveryId, status) => {
        const response = await apiClient.put(`/deliveries/${deliveryId}/status`, { status });
        return response;
    },

    /**
     * Cancel delivery
     * POST /api/deliveries/{id}/cancel
     * @param {number} deliveryId
     * @param {string} reason
     * @returns {Promise<Object>}
     */
    cancel: async (deliveryId, reason) => {
        const response = await apiClient.post(`/deliveries/${deliveryId}/cancel`, { reason });
        return response;
    },
};

export default deliveryService;
