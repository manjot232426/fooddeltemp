import apiClient from './apiClient';

const ownerService = {
    /**
     * Get owner dashboard data
     * GET /api/owner/dashboard
     * @returns {Promise<Object>} - { todayOrders, todayRevenue, pendingOrders, avgRating, recentOrders, revenueData }
     */
    getDashboard: async () => {
        const response = await apiClient.get('/owner/dashboard');
        return response;
    },

    /**
     * Get owner's restaurants
     * GET /api/owner/restaurants
     * @returns {Promise<Array>}
     */
    getRestaurants: async () => {
        const response = await apiClient.get('/owner/restaurants');
        return response;
    },

    /**
     * Get restaurant statistics
     * GET /api/owner/restaurants/{id}/stats
     * @param {number} restaurantId
     * @returns {Promise<Object>} - { totalOrders, todayOrders, totalRevenue, todayRevenue, avgRating, pendingOrders }
     */
    getRestaurantStats: async (restaurantId) => {
        const response = await apiClient.get(`/owner/restaurants/${restaurantId}/stats`);
        return response;
    },
};

export default ownerService;
