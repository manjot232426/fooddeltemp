import apiClient from './apiClient';
import orderService from './orderService';
import restaurantService from './restaurantService';

const agentService = {
    /**
     * Get active deliveries for agent with enriched data
     * GET /api/agents/{agentId}/deliveries/active
     * @param {number} agentId
     * @returns {Promise<Array>}
     */
    getActiveDeliveries: async (agentId) => {
        const deliveries = await apiClient.get(`/agents/${agentId}/deliveries/active`);

        // Enrich with order and restaurant data
        const enrichedDeliveries = await Promise.all(
            deliveries.map(async (delivery) => {
                try {
                    // Get order details
                    const order = await orderService.getById(delivery.orderId);

                    // Get restaurant details
                    let restaurant = null;
                    if (order.restaurantId) {
                        restaurant = await restaurantService.getById(order.restaurantId);
                    }

                    return {
                        ...delivery,
                        order,
                        restaurant,
                        restaurantName: restaurant?.name || 'Restaurant',
                        customerName: order?.customerName || 'Customer',
                        items: order?.items || []
                    };
                } catch (error) {
                    console.error('Error enriching delivery:', error);
                    return delivery;
                }
            })
        );

        return enrichedDeliveries;
    },

    /**
     * Get delivery history for agent
     * GET /api/agents/{agentId}/deliveries/history
     * @param {number} agentId
     * @param {number} limit - Number of records to fetch (default: 20)
     * @returns {Promise<Array>}
     */
    getDeliveryHistory: async (agentId, limit = 20) => {
        const response = await apiClient.get(`/agents/${agentId}/deliveries/history`, {
            params: { limit },
        });
        return response;
    },

    /**
     * Accept delivery assignment
     * POST /api/agents/{agentId}/deliveries/{deliveryId}/accept
     * @param {number} agentId
     * @param {number} deliveryId
     * @returns {Promise<Object>}
     */
    acceptDelivery: async (agentId, deliveryId) => {
        const response = await apiClient.post(`/agents/${agentId}/deliveries/${deliveryId}/accept`);
        return response;
    },

    /**
     * Reject delivery assignment
     * POST /api/agents/{agentId}/deliveries/{deliveryId}/reject
     * @param {number} agentId
     * @param {number} deliveryId
     * @param {string} reason
     * @returns {Promise<Object>}
     */
    rejectDelivery: async (agentId, deliveryId, reason) => {
        const response = await apiClient.post(`/agents/${agentId}/deliveries/${deliveryId}/reject`, {
            reason,
        });
        return response;
    },

    /**
     * Mark arrival at pickup location
     * POST /api/agents/{agentId}/deliveries/{deliveryId}/arrive-pickup
     * @param {number} agentId
     * @param {number} deliveryId
     * @returns {Promise<Object>}
     */
    arriveAtPickup: async (agentId, deliveryId) => {
        const response = await apiClient.post(`/agents/${agentId}/deliveries/${deliveryId}/arrive-pickup`);
        return response;
    },

    /**
     * Pickup order from restaurant
     * POST /api/agents/{agentId}/deliveries/{deliveryId}/pickup
     * @param {number} agentId
     * @param {number} deliveryId
     * @returns {Promise<Object>}
     */
    pickupOrder: async (agentId, deliveryId) => {
        const response = await apiClient.post(`/agents/${agentId}/deliveries/${deliveryId}/pickup`);
        return response;
    },

    /**
     * Mark arrival at delivery location
     * POST /api/agents/{agentId}/deliveries/{deliveryId}/arrive-delivery
     * @param {number} agentId
     * @param {number} deliveryId
     * @returns {Promise<Object>}
     */
    arriveAtDelivery: async (agentId, deliveryId) => {
        const response = await apiClient.post(`/agents/${agentId}/deliveries/${deliveryId}/arrive-delivery`);
        return response;
    },

    /**
     * Complete delivery
     * POST /api/agents/{agentId}/deliveries/{deliveryId}/complete
     * @param {number} agentId
     * @param {number} deliveryId
     * @param {string} notes - Delivery completion notes
     * @returns {Promise<Object>}
     */
    completeDelivery: async (agentId, deliveryId, notes = '') => {
        const response = await apiClient.post(`/agents/${agentId}/deliveries/${deliveryId}/complete`, {
            notes,
        });
        return response;
    },

    /**
     * Toggle agent status (AVAILABLE, OFFLINE, BUSY)
     * PUT /api/agents/{agentId}/status
     * @param {number} agentId
     * @param {string} status - AVAILABLE | OFFLINE | BUSY
     * @returns {Promise<Object>}
     */
    toggleStatus: async (agentId, status) => {
        const response = await apiClient.put(`/agents/${agentId}/status?status=${status}`);
        return response;
    },

    /**
     * Get agent earnings
     * GET /api/agents/{agentId}/earnings
     * @param {number} agentId
     * @returns {Promise<Object>} - { todayEarnings, weekEarnings, monthEarnings, totalDeliveries, avgRating }
     */
    getEarnings: async (agentId) => {
        const response = await apiClient.get(`/agents/${agentId}/earnings`);
        return response;
    },

    /**
     * Get all available agents
     * GET /api/agents/available
     * @returns {Promise<Array>}
     */
    getAvailableAgents: async () => {
        const response = await apiClient.get('/agents/available');
        return response;
    },

    /**
     * Get all agents
     * GET /api/agents
     * @returns {Promise<Array>}
     */
    getAllAgents: async () => {
        const response = await apiClient.get('/agents');
        return response;
    },

    /**
     * Calculate estimated time based on distance
     * @param {number} distanceKm
     * @returns {number} estimated time in minutes
     */
    calculateEstimatedTime: (distanceKm) => {
        // Average speed: 30 km/h in city
        // Add 5 minutes buffer
        return Math.ceil((distanceKm / 30) * 60) + 5;
    },
};

export default agentService;
