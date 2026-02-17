import { useState, useEffect } from 'react';
import { Search, Filter, Download } from 'lucide-react';
import { Card } from '../../components/Card';
import { Button } from '../../components/Button';
import { Badge } from '../../components/Badge';
import { AdminNav } from '../../components/AdminNav';
import orderService from '../../services/orderService';
import { toast } from 'sonner';

export function AdminOrders() {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchQuery, setSearchQuery] = useState('');
  const [statusFilter, setStatusFilter] = useState('ALL');

  useEffect(() => {
    loadOrders();
  }, []);

  const loadOrders = async () => {
    try {
      const data = await orderService.getAll();
      setOrders(data);
    } catch (error) {
      console.error('Error loading orders:', error);
      toast.error('Failed to load orders');
    } finally {
      setLoading(false);
    }
  };

  const getStatusBadgeVariant = (status) => {
    switch (status) {
      case 'PENDING': return 'warning';
      case 'CONFIRMED': return 'info';
      case 'PREPARING': return 'warning';
      case 'READY': return 'info';
      case 'OUT_FOR_DELIVERY': return 'info';
      case 'DELIVERED': return 'success';
      case 'CANCELLED': return 'error';
      default: return 'default';
    }
  };

  const formatDate = (dateString) => {
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  };

  const filteredOrders = orders.filter(order => {
    const matchesSearch =
      order.id.toString().includes(searchQuery) ||
      order.restaurantName?.toLowerCase().includes(searchQuery.toLowerCase()) ||
      order.agentName?.toLowerCase().includes(searchQuery.toLowerCase());

    const matchesStatus = statusFilter === 'ALL' || order.status === statusFilter;

    return matchesSearch && matchesStatus;
  });

  const getTotalRevenue = () => {
    return filteredOrders.reduce((sum, order) => sum + order.totalAmount, 0);
  };

  const handleExport = () => {
    const csv = [
      ['Order ID', 'Restaurant', 'Customer', 'Status', 'Amount', 'Date'].join(','),
      ...filteredOrders.map(order => [
        order.id,
        order.restaurantName,
        order.deliveryAddress.split(',')[0],
        order.status,
        order.totalAmount,
        order.createdAt
      ].join(','))
    ].join('\n');

    const blob = new Blob([csv], { type: 'text/csv' });
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `orders-${new Date().toISOString().split('T')[0]}.csv`;
    a.click();
    toast.success('Orders exported successfully');
  };

  return (
    <div className="min-h-screen bg-[#F9FAFB]">
      <AdminNav />
      <div className="p-6">
        <div className="max-w-7xl mx-auto">
          {/* Header */}
          <div className="mb-8 flex justify-between items-center">
            <div>
              <h1 className="text-3xl font-bold text-[#1F2937] mb-2">Order Management</h1>
              <p className="text-[#6B7280]">Monitor and manage all platform orders</p>
            </div>
            <Button variant="outline" className="gap-2" onClick={handleExport}>
              <Download size={18} />
              Export Orders
            </Button>
          </div>

          {/* Stats Cards */}
          <div className="grid grid-cols-1 md:grid-cols-4 gap-6 mb-6">
            <Card>
              <div className="p-6">
                <p className="text-[#6B7280] text-sm mb-1">Total Orders</p>
                <p className="text-3xl font-bold text-[#1F2937]">{filteredOrders.length}</p>
              </div>
            </Card>
            <Card>
              <div className="p-6">
                <p className="text-[#6B7280] text-sm mb-1">Total Revenue</p>
                <p className="text-3xl font-bold text-green-600">${getTotalRevenue().toFixed(2)}</p>
              </div>
            </Card>
            <Card>
              <div className="p-6">
                <p className="text-[#6B7280] text-sm mb-1">Active Orders</p>
                <p className="text-3xl font-bold text-amber-600">
                  {filteredOrders.filter(o => !['DELIVERED', 'CANCELLED'].includes(o.status)).length}
                </p>
              </div>
            </Card>
            <Card>
              <div className="p-6">
                <p className="text-[#6B7280] text-sm mb-1">Delivered Today</p>
                <p className="text-3xl font-bold text-green-600">
                  {filteredOrders.filter(o => o.status === 'DELIVERED').length}
                </p>
              </div>
            </Card>
          </div>

          <Card>
            <div className="p-6">
              {/* Search and Filters */}
              <div className="flex flex-col md:flex-row gap-4 mb-6">
                <div className="flex-1">
                  <div className="relative">
                    <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-[#6B7280]" size={20} />
                    <input
                      type="text"
                      placeholder="Search by order ID, restaurant, or agent..."
                      value={searchQuery}
                      onChange={(e) => setSearchQuery(e.target.value)}
                      className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-[#FF6B35] focus:border-transparent"
                    />
                  </div>
                </div>

                <select
                  value={statusFilter}
                  onChange={(e) => setStatusFilter(e.target.value)}
                  className="px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-[#FF6B35] focus:border-transparent"
                >
                  <option value="ALL">All Status</option>
                  <option value="PENDING">Pending</option>
                  <option value="CONFIRMED">Confirmed</option>
                  <option value="PREPARING">Preparing</option>
                  <option value="READY">Ready</option>
                  <option value="OUT_FOR_DELIVERY">Out for Delivery</option>
                  <option value="DELIVERED">Delivered</option>
                  <option value="CANCELLED">Cancelled</option>
                </select>
              </div>

              {/* Orders Table */}
              {loading ? (
                <div className="text-center py-12">
                  <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-[#FF6B35] mx-auto mb-4"></div>
                  <p className="text-[#6B7280]">Loading orders...</p>
                </div>
              ) : filteredOrders.length === 0 ? (
                <div className="text-center py-12">
                  <p className="text-[#6B7280] mb-4">No orders found</p>
                </div>
              ) : (
                <div className="overflow-x-auto">
                  <table className="w-full">
                    <thead>
                      <tr className="border-b border-gray-200">
                        <th className="text-left py-3 px-4 text-sm font-medium text-[#6B7280]">Order ID</th>
                        <th className="text-left py-3 px-4 text-sm font-medium text-[#6B7280]">Restaurant</th>
                        <th className="text-left py-3 px-4 text-sm font-medium text-[#6B7280]">Customer</th>
                        <th className="text-left py-3 px-4 text-sm font-medium text-[#6B7280]">Agent</th>
                        <th className="text-left py-3 px-4 text-sm font-medium text-[#6B7280]">Status</th>
                        <th className="text-left py-3 px-4 text-sm font-medium text-[#6B7280]">Amount</th>
                        <th className="text-left py-3 px-4 text-sm font-medium text-[#6B7280]">Date</th>
                      </tr>
                    </thead>
                    <tbody>
                      {filteredOrders.map((order) => (
                        <tr key={order.id} className="border-b border-gray-100 hover:bg-gray-50">
                          <td className="py-4 px-4">
                            <span className="font-medium text-[#FF6B35]">#{order.id}</span>
                          </td>
                          <td className="py-4 px-4">
                            <p className="font-medium text-[#1F2937]">{order.restaurantName}</p>
                            <p className="text-sm text-[#6B7280]">{order.items?.length || 0} items</p>
                          </td>
                          <td className="py-4 px-4">
                            <p className="text-[#1F2937]">{order.deliveryAddress?.split(',')[0]}</p>
                            <p className="text-sm text-[#6B7280]">ID: {order.customerId}</p>
                          </td>
                          <td className="py-4 px-4 text-[#6B7280]">
                            {order.agentName || 'Not assigned'}
                          </td>
                          <td className="py-4 px-4">
                            <Badge variant={getStatusBadgeVariant(order.status)}>
                              {order.status}
                            </Badge>
                          </td>
                          <td className="py-4 px-4">
                            <span className="font-medium text-[#1F2937]">
                              ${order.totalAmount.toFixed(2)}
                            </span>
                          </td>
                          <td className="py-4 px-4 text-[#6B7280] text-sm">
                            {formatDate(order.createdAt)}
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          </Card>
        </div>
      </div>
    </div>
  );
}
