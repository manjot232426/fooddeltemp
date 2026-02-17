import apiClient from './apiClient';

const adminService = {
    // ============ System Stats & Health ============

    /**
     * Get system statistics
     * GET /api/admin/stats
     * @returns {Promise<Object>} - { totalUsers, totalRestaurants, activeOrders, totalRevenue, usersByRole }
     */
    getStats: async () => {
        const response = await apiClient.get('/admin/stats');
        return response;
    },

    /**
     * Get service health status
     * GET /api/admin/health
     * @returns {Promise<Object>} - { services: [{ name, status, responseTime, lastCheck }] }
     */
    getHealth: async () => {
        const response = await apiClient.get('/admin/health');
        return response;
    },

    // ============ User Management ============

    /**
     * Get all users (paginated)
     * GET /api/admin/users
     * @param {number} page - Page number (default: 0)
     * @param {number} size - Page size (default: 20)
     * @returns {Promise<Object>} - Paginated user list
     */
    getUsers: async (page = 0, size = 20) => {
        const response = await apiClient.get('/admin/users', {
            params: { page, size },
        });
        return response;
    },

    /**
     * Search users
     * GET /api/admin/users/search
     * @param {string} query - Search query
     * @param {string} role - Filter by role (optional)
     * @returns {Promise<Array>}
     */
    searchUsers: async (query, role = null) => {
        const params = { query };
        if (role) params.role = role;
        const response = await apiClient.get('/admin/users/search', { params });
        return response;
    },

    /**
     * Update user role
     * PUT /api/admin/users/{userId}/role
     * @param {number} userId
     * @param {string} role - CUSTOMER, OWNER, AGENT, ADMIN
     * @returns {Promise<Object>}
     */
    updateUserRole: async (userId, role) => {
        const response = await apiClient.put(`/admin/users/${userId}/role`, { role });
        return response;
    },

    /**
     * Delete user
     * DELETE /api/admin/users/{userId}
     * @param {number} userId
     * @returns {Promise<void>}
     */
    deleteUser: async (userId) => {
        const response = await apiClient.delete(`/admin/users/${userId}`);
        return response;
    },

    // ============ Campaign Management ============

    /**
     * Get all campaigns
     * GET /api/campaigns
     * @returns {Promise<Array>}
     */
    getCampaigns: async () => {
        const response = await apiClient.get('/campaigns');
        return response;
    },

    /**
     * Create new campaign
     * POST /api/campaigns
     * @param {Object} campaignData - { name, description, targetAudience, templateId, scheduledAt }
     * @returns {Promise<Object>}
     */
    createCampaign: async (campaignData) => {
        const response = await apiClient.post('/campaigns', campaignData);
        return response;
    },

    /**
     * Send campaign
     * POST /api/campaigns/{campaignId}/send
     * @param {number} campaignId
     * @returns {Promise<Object>}
     */
    sendCampaign: async (campaignId) => {
        const response = await apiClient.post(`/campaigns/${campaignId}/send`);
        return response;
    },

    /**
     * Get campaign analytics
     * GET /api/campaigns/{campaignId}/analytics
     * @param {number} campaignId
     * @returns {Promise<Object>} - { sent, delivered, opened, clicked, failed }
     */
    getCampaignAnalytics: async (campaignId) => {
        const response = await apiClient.get(`/campaigns/${campaignId}/analytics`);
        return response;
    },

    /**
     * Delete campaign
     * DELETE /api/campaigns/{campaignId}
     * @param {number} campaignId
     * @returns {Promise<void>}
     */
    deleteCampaign: async (campaignId) => {
        const response = await apiClient.delete(`/campaigns/${campaignId}`);
        return response;
    },

    // ============ Template Management ============

    /**
     * Get all templates
     * GET /api/templates
     * @returns {Promise<Array>}
     */
    getTemplates: async () => {
        const response = await apiClient.get('/templates');
        return response;
    },

    /**
     * Create new template
     * POST /api/templates
     * @param {Object} templateData - { name, subject, body, type }
     * @returns {Promise<Object>}
     */
    createTemplate: async (templateData) => {
        const response = await apiClient.post('/templates', templateData);
        return response;
    },

    /**
     * Update template
     * PUT /api/templates/{templateId}
     * @param {number} templateId
     * @param {Object} templateData - { name, subject, body, type }
     * @returns {Promise<Object>}
     */
    updateTemplate: async (templateId, templateData) => {
        const response = await apiClient.put(`/templates/${templateId}`, templateData);
        return response;
    },

    /**
     * Delete template
     * DELETE /api/templates/{templateId}
     * @param {number} templateId
     * @returns {Promise<void>}
     */
    deleteTemplate: async (templateId) => {
        const response = await apiClient.delete(`/templates/${templateId}`);
        return response;
    },
};

export default adminService;
