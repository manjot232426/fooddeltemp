import apiClient from './apiClient';

const restaurantService = {
  /**
   * Get all restaurants
   * GET /api/restaurants
   * @returns {Promise<Array>}
   */
  getAll: async () => {
    const response = await apiClient.get('/restaurants');
    return response;
  },

  /**
   * Get restaurant by ID
   * GET /api/restaurants/{id}
   * @param {number} id
   * @returns {Promise<Object>}
   */
  getById: async (id) => {
    const response = await apiClient.get(`/restaurants/${id}`);
    return response;
  },

  /**
   * Get menu items for a restaurant
   * GET /api/restaurants/{restaurantId}/menu
   * @param {number} restaurantId
   * @returns {Promise<Array>}
   */
  getMenu: async (restaurantId) => {
    const response = await apiClient.get(`/restaurants/${restaurantId}/menu`);
    return response;
  },

  /**
   * Get menu item by ID
   * GET /api/menu/{menuId}
   * @param {number} menuId
   * @returns {Promise<Object>}
   */
  getMenuItem: async (menuId) => {
    const response = await apiClient.get(`/menu/${menuId}`);
    return response;
  },

  /**
   * Get restaurants by owner ID (OWNER only)
   * GET /api/restaurants/owner/{ownerId}
   * @param {number} ownerId
   * @returns {Promise<Array>}
   */
  getByOwner: async (ownerId) => {
    const response = await apiClient.get(`/restaurants/owner/${ownerId}`);
    return response;
  },

  /**
   * Create restaurant (OWNER only)
   * POST /api/restaurants
   * @param {Object} restaurantData
   * @returns {Promise<Object>}
   */
  create: async (restaurantData) => {
    const response = await apiClient.post('/restaurants', restaurantData);
    return response;
  },

  /**
   * Update restaurant (OWNER only)
   * PUT /api/restaurants/{id}
   * @param {number} id
   * @param {Object} restaurantData
   * @returns {Promise<Object>}
   */
  update: async (id, restaurantData) => {
    const response = await apiClient.put(`/restaurants/${id}`, restaurantData);
    return response;
  },

  /**
   * Delete restaurant (OWNER only)
   * DELETE /api/restaurants/{id}
   * @param {number} id
   * @returns {Promise<Object>}
   */
  delete: async (id) => {
    const response = await apiClient.delete(`/restaurants/${id}`);
    return response;
  },

  /**
   * Update restaurant status (OWNER only)
   * PATCH /api/restaurants/{id}/status
   * @param {number} id
   * @param {boolean} active
   * @returns {Promise<Object>}
   */
  updateStatus: async (id, active) => {
    const response = await apiClient.patch(`/restaurants/${id}/status`, { active });
    return response;
  },

  /**
   * Add menu item (OWNER only)
   * POST /api/restaurants/{restaurantId}/menu
   * @param {number} restaurantId
   * @param {Object} menuItemData
   * @returns {Promise<Object>}
   */
  addMenuItem: async (restaurantId, menuItemData) => {
    const response = await apiClient.post(`/restaurants/${restaurantId}/menu`, menuItemData);
    return response;
  },

  /**
   * Update menu item (OWNER only)
   * PUT /api/menu/{menuId}
   * @param {number} menuId
   * @param {Object} menuItemData
   * @returns {Promise<Object>}
   */
  updateMenuItem: async (menuId, menuItemData) => {
    const response = await apiClient.put(`/menu/${menuId}`, menuItemData);
    return response;
  },

  /**
   * Delete menu item (OWNER only)
   * DELETE /api/menu/{menuId}
   * @param {number} menuId
   * @returns {Promise<Object>}
   */
  deleteMenuItem: async (menuId) => {
    const response = await apiClient.delete(`/menu/${menuId}`);
    return response;
  },

  /**
   * Update menu item availability (OWNER only)
   * PATCH /api/menu/{menuId}/status
   * @param {number} menuId
   * @param {boolean} available
   * @returns {Promise<Object>}
   */
  updateMenuItemStatus: async (menuId, available) => {
    const response = await apiClient.patch(`/menu/${menuId}/status`, { available });
    return response;
  },
};

export default restaurantService;
