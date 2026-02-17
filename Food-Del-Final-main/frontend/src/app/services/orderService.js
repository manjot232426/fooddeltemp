import apiClient from './apiClient';

const orderService = {
  /**
   * Create new order (CUSTOMER only)
   * POST /api/orders
   * @param {Object} orderData - { customerId, restaurantId, items, deliveryAddress, paymentMethod, totalAmount }
   * @returns {Promise<Object>}
   */
  create: async (orderData) => {
    const response = await apiClient.post('/orders', orderData);
    return response;
  },

  /**
   * Get order by ID
   * GET /api/orders/{id}
   * @param {number} orderId
   * @returns {Promise<Object>}
   */
  getById: async (orderId) => {
    const response = await apiClient.get(`/orders/${orderId}`);
    return response;
  },

  /**
   * Get orders by customer ID
   * GET /api/orders/customer/{customerId}
   * @param {number} customerId
   * @returns {Promise<Array>}
   */
  getByCustomer: async (customerId) => {
    const response = await apiClient.get(`/orders/customer/${customerId}`);
    return response;
  },

  /**
   * Get orders by restaurant ID (OWNER only)
   * GET /api/orders/restaurant/{restaurantId}
   * @param {number} restaurantId
   * @returns {Promise<Array>}
   */
  getByRestaurant: async (restaurantId) => {
    const response = await apiClient.get(`/orders/restaurant/${restaurantId}`);
    return response;
  },

  /**
   * Get all orders (ADMIN only)
   * GET /api/orders
   * @returns {Promise<Array>}
   */
  getAll: async () => {
    const response = await apiClient.get('/orders');
    return response;
  },

  /**
   * Update order status
   * PUT /api/orders/{id}/status
   * @param {number} orderId
   * @param {string} status - PENDING, CONFIRMED, PREPARING, READY, OUT_FOR_DELIVERY, DELIVERED, CANCELLED
   * @returns {Promise<Object>}
   */
  updateStatus: async (orderId, status) => {
    const response = await apiClient.put(`/orders/${orderId}/status`, { status });
    return response;
  },

  /**
   * Cancel order
   * DELETE /api/orders/{id}
   * @param {number} orderId
   * @returns {Promise<void>}
   */
  cancel: async (orderId) => {
    const response = await apiClient.delete(`/orders/${orderId}`);
    return response;
  },
};

export default orderService;
