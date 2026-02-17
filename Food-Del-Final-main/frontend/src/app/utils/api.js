// Cart management (using localStorage)
export const cartAPI = {
  getCart: () => {
    const cart = localStorage.getItem('cart');
    return cart ? JSON.parse(cart) : { items: [], restaurantId: null };
  },

  addToCart: (restaurantId, item) => {
    const cart = cartAPI.getCart();

    // Clear cart if different restaurant
    if (cart.restaurantId && cart.restaurantId !== restaurantId) {
      cart.items = [];
    }

    cart.restaurantId = restaurantId;

    // Check if item exists
    const existingItem = cart.items.find(i => i.menuItemId === item.menuItemId);
    if (existingItem) {
      existingItem.quantity += 1;
    } else {
      cart.items.push({ ...item, quantity: 1 });
    }

    localStorage.setItem('cart', JSON.stringify(cart));
    return cart;
  },

  updateQuantity: (menuItemId, quantity) => {
    const cart = cartAPI.getCart();
    const item = cart.items.find(i => i.menuItemId === menuItemId);

    if (item) {
      if (quantity <= 0) {
        cart.items = cart.items.filter(i => i.menuItemId !== menuItemId);
      } else {
        item.quantity = quantity;
      }
    }

    if (cart.items.length === 0) {
      cart.restaurantId = null;
    }

    localStorage.setItem('cart', JSON.stringify(cart));
    return cart;
  },

  clearCart: () => {
    localStorage.removeItem('cart');
    return { items: [], restaurantId: null };
  }
};

// User session management
export const sessionAPI = {
  getCurrentUser: () => {
    const user = localStorage.getItem('currentUser');
    return user ? JSON.parse(user) : null;
  },

  setCurrentUser: (user) => {
    localStorage.setItem('currentUser', JSON.stringify(user));
  },

  clearSession: () => {
    localStorage.removeItem('currentUser');
    localStorage.removeItem('cart');
  }
};