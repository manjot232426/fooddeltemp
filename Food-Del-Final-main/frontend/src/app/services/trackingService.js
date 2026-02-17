import apiClient from './apiClient';

const trackingService = {
    /**
     * Get order tracking information
     * GET /api/tracking/order/{orderId}
     * @param {number} orderId
     * @returns {Promise<Object>} - { orderId, status, estimatedDeliveryTime, agentName, agentPhone, currentLocation, timeline }
     */
    getOrderTracking: async (orderId) => {
        const response = await apiClient.get(`/tracking/order/${orderId}`);
        return response;
    },

    /**
     * Get active orders for customer
     * GET /api/tracking/customer/{customerId}/active
     * @param {number} customerId
     * @returns {Promise<Array>}
     */
    getActiveOrders: async (customerId) => {
        const response = await apiClient.get(`/tracking/customer/${customerId}/active`);
        return response;
    },

    /**
     * Get order timeline/history
     * GET /api/tracking/order/{orderId}/timeline
     * @param {number} orderId
     * @returns {Promise<Array>} - Array of { status, timestamp, message }
     */
    getOrderTimeline: async (orderId) => {
        const response = await apiClient.get(`/tracking/order/${orderId}/timeline`);
        return response;
    },
};

export default trackingService;
