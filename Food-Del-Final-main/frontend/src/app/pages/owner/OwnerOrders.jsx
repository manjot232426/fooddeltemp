import { useState, useEffect } from 'react';
import { RefreshCw } from 'lucide-react';
import { Card } from '../../components/Card';
import { Badge } from '../../components/Badge';
import orderService from '../../services/orderService';
import restaurantService from '../../services/restaurantService';
import { sessionAPI } from '../../utils/api';
import { toast } from 'sonner';

export function OwnerOrders() {
  const [orders, setOrders] = useState([]);
  const [selectedStatus, setSelectedStatus] = useState('All');
  const [loading, setLoading] = useState(true);
  const [lastRefresh, setLastRefresh] = useState(new Date());
  const [user] = useState(sessionAPI.getCurrentUser());
  const [restaurantId, setRestaurantId] = useState(null);

  const statusTabs = ['All', 'Pending', 'Confirmed', 'Preparing', 'Ready', 'Completed'];

  useEffect(() => {
    // Get owner's first restaurant
    const getRestaurant = async () => {
      if (!user) {
        setLoading(false);
        return;
      }

      try {
        const ownerId = user.userId || user.id;
        const restaurants = await restaurantService.getByOwner(ownerId);
        if (restaurants && restaurants.length > 0) {
          setRestaurantId(restaurants[0].id);
        } else {
          // No restaurant found, stop loading
          setLoading(false);
        }
      } catch (error) {
        console.error('Error loading restaurant:', error);
        toast.error('Failed to load restaurant');
        setLoading(false);
      }
    };

    getRestaurant();
  }, [user]);

  useEffect(() => {
    if (restaurantId) {
      fetchOrders();
      // Auto-refresh every 30 seconds
      const interval = setInterval(() => {
        fetchOrders();
      }, 30000);

      return () => clearInterval(interval);
    }
  }, [restaurantId]);

  const fetchOrders = async () => {
    if (!restaurantId) return;

    try {
      setLoading(true);
      const data = await orderService.getByRestaurant(restaurantId);
      console.log('Orders received:', data); // Debug log

      // Ensure all orders have a status field
      const ordersWithStatus = data.map(order => ({
        ...order,
        status: order.status || order.orderStatus || 'PENDING' // Try multiple field names
      }));

      console.log('Orders with status:', ordersWithStatus); // Debug log
      setOrders(ordersWithStatus);
      setLastRefresh(new Date());
    } catch (error) {
      console.error('Error loading orders:', error);
      // Don't show toast on auto-refresh errors
      if (!orders.length) {
        toast.error(error.message || 'Failed to load orders');
      }
    } finally {
      setLoading(false);
    }
  };

  const filteredOrders = selectedStatus === 'All'
    ? orders
    : orders.filter(order => order.status === selectedStatus.toUpperCase());

  const getStatusBadgeVariant = (status) => {
    const variants = {
      PENDING: 'warning',
      CONFIRMED: 'info',
      PREPARING: 'warning',
      READY: 'success',
      COMPLETED: 'default'
    };
    return variants[status] || 'default';
  };

  const updateOrderStatus = async (orderId, newStatus) => {
    try {
      // Optimistic update
      setOrders(prevOrders => prevOrders.map(order =>
        order.id === orderId ? { ...order, status: newStatus } : order
      ));

      await orderService.updateStatus(orderId, newStatus);
      toast.success(`Order status updated to ${newStatus}`);
    } catch (error) {
      console.error('Error updating order status:', error);
      toast.error(error.message || 'Failed to update order status');
      // Revert on failure
      fetchOrders();
    }
  };

  const cancelOrder = async (orderId) => {
    if (!confirm('Are you sure you want to cancel this order? This action cannot be undone.')) return;

    try {
      setOrders(prevOrders => prevOrders.filter(order => order.id !== orderId));
      await orderService.cancel(orderId);
      toast.success('Order cancelled successfully');
    } catch (error) {
      console.error('Error cancelling order:', error);
      toast.error(error.message || 'Failed to cancel order');
      fetchOrders();
    }
  };

  const getStatusOptions = (currentStatus) => {
    // Safety check for undefined status
    if (!currentStatus) {
      console.warn('Order has undefined status, defaulting to PENDING');
      return ['PENDING', 'CONFIRMED', 'CANCELLED'];
    }

    const validTransitions = {
      'PENDING': ['PENDING', 'CONFIRMED', 'CANCELLED'],
      'CONFIRMED': ['CONFIRMED', 'PREPARING', 'CANCELLED'],
      'PREPARING': ['PREPARING', 'READY', 'CANCELLED'],
      'READY': ['READY', 'COMPLETED'],
      'COMPLETED': ['COMPLETED'],
      'CANCELLED': ['CANCELLED']
    };

    // Return only valid transitions for the current status
    const options = validTransitions[currentStatus] || [currentStatus];
    console.log('Status options for', currentStatus, ':', options); // Debug log
    return options;
  };

  const getTimeSince = (date) => {
    const minutes = Math.floor((new Date() - date) / 60000);
    if (minutes < 1) return 'Just now';
    if (minutes < 60) return `${minutes} min ago`;
    const hours = Math.floor(minutes / 60);
    return `${hours} hour${hours > 1 ? 's' : ''} ago`;
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-[#F9FAFB] flex items-center justify-center">
        <div className="text-[#6B7280]">Loading...</div>
      </div>
    );
  }

  // No restaurant found
  if (!restaurantId) {
    return (
      <div className="min-h-screen bg-[#F9FAFB]">
        {/* Header */}
        <header className="bg-[#004E89] text-white">
          <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
            <div className="flex justify-between items-center">
              <div>
                <h1 className="text-2xl sm:text-3xl font-bold">Order Management</h1>
                <p className="text-[#E0E7FF] mt-1">Track and manage incoming orders</p>
              </div>
              <nav className="hidden md:flex gap-4">
                <a href="/owner/dashboard" className="px-4 py-2 hover:bg-white/10 rounded-lg transition">
                  Dashboard
                </a>
                <a href="/owner/restaurants" className="px-4 py-2 hover:bg-white/10 rounded-lg transition">
                  Restaurants
                </a>
                <a href="/owner/menu" className="px-4 py-2 hover:bg-white/10 rounded-lg transition">
                  Menu
                </a>
                <a href="/owner/orders" className="px-4 py-2 bg-white/10 rounded-lg hover:bg-white/20 transition">
                  Orders
                </a>
              </nav>
            </div>
          </div>
        </header>

        <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
          <Card className="p-12 text-center">
            <div className="max-w-md mx-auto">
              <svg className="mx-auto h-12 w-12 text-[#9CA3AF]" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4" />
              </svg>
              <h3 className="mt-4 text-lg font-medium text-[#1F2937]">No Restaurant Found</h3>
              <p className="mt-2 text-[#6B7280]">
                You need to create a restaurant before you can manage orders.
              </p>
              <div className="mt-6">
                <a
                  href="/owner/restaurants"
                  className="inline-flex items-center px-4 py-2 bg-[#FF6B35] text-white rounded-lg hover:bg-[#E55A2B] transition"
                >
                  Go to Restaurants
                </a>
              </div>
              <div className="mt-4 p-4 bg-[#FEF3C7] rounded-lg text-left">
                <p className="text-sm text-[#92400E] font-medium">Quick Setup:</p>
                <p className="text-sm text-[#78350F] mt-1">
                  Run this command to create test restaurant data:
                </p>
                <code className="block mt-2 p-2 bg-white rounded text-xs text-[#1F2937]">
                  .\setup-owner-simple.ps1
                </code>
              </div>
            </div>
          </Card>
        </main>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-[#F9FAFB]">
      {/* Header */}
      <header className="bg-[#004E89] text-white">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
          <div className="flex justify-between items-center">
            <div>
              <h1 className="text-2xl sm:text-3xl font-bold">Order Management</h1>
              <p className="text-[#E0E7FF] mt-1">Track and manage incoming orders</p>
            </div>
            <nav className="hidden md:flex gap-4">
              <a href="/owner/dashboard" className="px-4 py-2 hover:bg-white/10 rounded-lg transition">
                Dashboard
              </a>
              <a href="/owner/restaurants" className="px-4 py-2 hover:bg-white/10 rounded-lg transition">
                Restaurants
              </a>
              <a href="/owner/menu" className="px-4 py-2 hover:bg-white/10 rounded-lg transition">
                Menu
              </a>
              <a href="/owner/orders" className="px-4 py-2 bg-white/10 rounded-lg hover:bg-white/20 transition">
                Orders
              </a>
            </nav>
          </div>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Auto-refresh indicator */}
        <div className="flex justify-between items-center mb-6">
          <div className="flex items-center gap-2 text-sm text-[#6B7280]">
            <RefreshCw className="w-4 h-4" />
            <span>Last updated: {lastRefresh.toLocaleTimeString()}</span>
            <span className="text-[#10B981]">(Auto-refresh every 30s)</span>
          </div>
          <button
            onClick={fetchOrders}
            className="flex items-center gap-2 px-4 py-2 text-[#FF6B35] hover:bg-[#FEE2E2] rounded-lg transition"
          >
            <RefreshCw className="w-4 h-4" />
            Refresh Now
          </button>
        </div>

        {/* Status Filter Tabs */}
        <div className="flex gap-2 mb-6 overflow-x-auto pb-2">
          {statusTabs.map((status) => {
            const count = status === 'All'
              ? orders.length
              : orders.filter(o => o.status === status.toUpperCase()).length;

            return (
              <button
                key={status}
                onClick={() => setSelectedStatus(status)}
                className={`px-6 py-3 rounded-lg font-medium whitespace-nowrap transition ${selectedStatus === status
                  ? 'bg-[#FF6B35] text-white shadow-lg'
                  : 'bg-white text-[#6B7280] hover:bg-[#F3F4F6]'
                  }`}
              >
                {status}
                <span className={`ml-2 px-2 py-0.5 rounded-full text-xs ${selectedStatus === status
                  ? 'bg-white/20'
                  : 'bg-[#F3F4F6]'
                  }`}>
                  {count}
                </span>
              </button>
            );
          })}
        </div>

        {/* Orders Table */}
        <Card className="overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead className="bg-[#F9FAFB]">
                <tr>
                  <th className="px-6 py-3 text-left text-xs font-medium text-[#6B7280] uppercase tracking-wider">
                    Order ID
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-[#6B7280] uppercase tracking-wider">
                    Customer
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-[#6B7280] uppercase tracking-wider">
                    Items
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-[#6B7280] uppercase tracking-wider">
                    Total
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-[#6B7280] uppercase tracking-wider">
                    Status
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-[#6B7280] uppercase tracking-wider">
                    Time
                  </th>
                  <th className="px-6 py-3 text-left text-xs font-medium text-[#6B7280] uppercase tracking-wider">
                    Actions
                  </th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-[#E5E7EB]">
                {filteredOrders.map((order) => (
                  <tr key={order.id} className="hover:bg-[#F9FAFB]">
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span className="font-medium text-[#1F2937]">#{order.id}</span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div>
                        <p className="font-medium text-[#1F2937]">{order.customerName}</p>
                      </div>
                    </td>
                    <td className="px-6 py-4">
                      <div>
                        <p className="text-sm text-[#6B7280]">{order.items?.length || 0} items</p>
                        <p className="text-xs text-[#9CA3AF] max-w-xs truncate">
                          {order.items?.map(item => `${item.name || item.menuItemName} x${item.quantity}`).join(', ') || 'No items'}
                        </p>
                      </div>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <span className="font-medium text-[#1F2937]">${order.totalAmount.toFixed(2)}</span>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <Badge variant={getStatusBadgeVariant(order.status || 'PENDING')}>
                        {order.status || 'PENDING'}
                      </Badge>
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap text-sm text-[#6B7280]">
                      {getTimeSince(order.createdAt)}
                    </td>
                    <td className="px-6 py-4 whitespace-nowrap">
                      <div className="flex items-center gap-2">
                        <select
                          value={order.status || 'PENDING'}
                          onChange={(e) => updateOrderStatus(order.id, e.target.value)}
                          className={`px-3 py-1.5 text-sm border border-[#D1D5DB] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#FF6B35] focus:border-transparent ${order.status === 'CANCELLED' || order.status === 'COMPLETED' ? 'opacity-50 cursor-not-allowed' : ''
                            }`}
                          disabled={order.status === 'CANCELLED' || order.status === 'COMPLETED'}
                        >
                          {getStatusOptions(order.status || 'PENDING').map((status) => (
                            <option key={status} value={status}>
                              {status === (order.status || 'PENDING') ? `✓ ${status}` : `→ ${status}`}
                            </option>
                          ))}
                        </select>
                        {order.status === 'PENDING' && (
                          <button
                            onClick={() => cancelOrder(order.id)}
                            className="text-[#EF4444] hover:bg-[#FEE2E2] p-1.5 rounded-lg transition"
                            title="Cancel Order"
                          >
                            <span className="sr-only">Cancel</span>
                            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" className="lucide lucide-x-circle"><circle cx="12" cy="12" r="10" /><path d="m15 9-6 6" /><path d="m9 9 6 6" /></svg>
                          </button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {/* Empty State */}
          {filteredOrders.length === 0 && (
            <div className="p-12 text-center">
              <div className="max-w-md mx-auto">
                <p className="text-[#6B7280]">No orders found for this status</p>
              </div>
            </div>
          )}
        </Card>

        {/* Summary */}
        <div className="mt-6 grid grid-cols-1 sm:grid-cols-3 gap-4">
          <Card className="p-4 bg-[#FEF3C7]">
            <p className="text-sm text-[#92400E] font-medium">Pending</p>
            <p className="text-2xl font-bold text-[#78350F] mt-1">
              {orders.filter(o => o.status === 'PENDING').length}
            </p>
          </Card>
          <Card className="p-4 bg-[#FEE2E2]">
            <p className="text-sm text-[#991B1B] font-medium">In Progress</p>
            <p className="text-2xl font-bold text-[#7F1D1D] mt-1">
              {orders.filter(o => ['CONFIRMED', 'PREPARING', 'READY'].includes(o.status)).length}
            </p>
          </Card>
          <Card className="p-4 bg-[#D1FAE5]">
            <p className="text-sm text-[#065F46] font-medium">Completed Today</p>
            <p className="text-2xl font-bold text-[#064E3B] mt-1">
              {orders.filter(o => o.status === 'COMPLETED').length}
            </p>
          </Card>
        </div>
      </main>
    </div>
  );
}