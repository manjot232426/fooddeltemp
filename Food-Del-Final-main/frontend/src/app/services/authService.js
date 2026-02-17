import apiClient from './apiClient';

const authService = {
  /**
   * Login user
   * POST /api/auth/login
   * @param {string} email
   * @param {string} password
   * @returns {Promise<{token, userId, name, email, role}>}
   */
  login: async (email, password) => {
    const response = await apiClient.post('/auth/login', { email, password });
    return response;
  },

  /**
   * Register new user
   * POST /api/auth/register
   * @param {string} name
   * @param {string} email
   * @param {string} password
   * @param {string} role - CUSTOMER, OWNER, AGENT, ADMIN
   * @returns {Promise<{id, name, email, role, createdAt}>}
   */
  register: async (name, email, password, role) => {
    const response = await apiClient.post('/auth/register', {
      name,
      email,
      password,
      role,
    });
    return response;
  },

  /**
   * Get current user info
   * GET /api/users/me
   * @returns {Promise<{principal, authorities}>}
   */
  getCurrentUser: async () => {
    const response = await apiClient.get('/users/me');
    return response;
  },
};

export default authService;
