import { useState, useEffect } from 'react';
import { ArrowUpRight, ArrowDownRight, ShoppingBag, DollarSign, AlertCircle, Star } from 'lucide-react';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts';
import { Card } from '../../components/Card';
import { Badge } from '../../components/Badge';
import { OwnerNav } from '../../components/OwnerNav';
import ownerService from '../../services/ownerService';
import { sessionAPI } from '../../utils/api';
import { toast } from 'sonner';

export function OwnerDashboard() {
  const [dashboardData, setDashboardData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [user] = useState(sessionAPI.getCurrentUser());

  useEffect(() => {
    const fetchDashboard = async () => {
      if (!user) {
        toast.error('Please login to view dashboard');
        return;
      }

      try {
        setLoading(true);
        const data = await ownerService.getDashboard();
        setDashboardData(data);
      } catch (error) {
        console.error('Error loading dashboard:', error);
        toast.error(error.message || 'Failed to load dashboard data');
      } finally {
        setLoading(false);
      }
    };

    fetchDashboard();
  }, [user]);

  const getStatusBadgeVariant = (status) => {
    const variants = {
      CONFIRMED: 'info',
      PREPARING: 'warning',
      READY: 'success',
      COMPLETED: 'default'
    };
    return variants[status] || 'default';
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-[#F9FAFB] flex items-center justify-center">
        <div className="text-[#6B7280]">Loading...</div>
      </div>
    );
  }

  if (!dashboardData) {
    return (
      <div className="min-h-screen bg-[#F9FAFB] flex flex-col items-center justify-center border-red-500">
        <AlertCircle className="w-12 h-12 text-red-500 mb-4" />
        <h2 className="text-xl font-bold text-[#1F2937] mb-2">Failed to load dashboard</h2>
        <p className="text-[#6B7280] mb-6">We couldn't fetch your restaurant data. Please try again.</p>
        <button
          onClick={() => window.location.reload()}
          className="px-4 py-2 bg-[#FF6B35] text-white rounded-lg hover:bg-[#e55a2b] transition-colors"
        >
          Retry
        </button>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-[#F9FAFB]">
      <OwnerNav />
      <div className="p-6">
        <div className="max-w-7xl mx-auto">
          {/* Header */}
          <div className="mb-8">
            <h1 className="text-3xl font-bold text-[#1F2937] mb-2">Owner Dashboard</h1>
            <p className="text-[#6B7280]">Welcome back! Here's your restaurant overview</p>
          </div>

          {/* Summary Cards */}
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
            {/* Today's Orders */}
            <Card className="p-6">
              <div className="flex items-start justify-between">
                <div>
                  <p className="text-[#6B7280] text-sm font-medium mb-1">Today's Orders</p>
                  <p className="text-3xl font-bold text-[#1F2937]">{dashboardData.todayOrders || 0}</p>
                  <div className="flex items-center mt-2 text-sm">
                    {(dashboardData.todayOrdersTrend || 0) >= 0 ? (
                      <>
                        <ArrowUpRight className="w-4 h-4 text-[#10B981] mr-1" />
                        <span className="text-[#10B981] font-medium">{dashboardData.todayOrdersTrend || 0}%</span>
                      </>
                    ) : (
                      <>
                        <ArrowDownRight className="w-4 h-4 text-[#EF4444] mr-1" />
                        <span className="text-[#EF4444] font-medium">{Math.abs(dashboardData.todayOrdersTrend || 0)}%</span>
                      </>
                    )}
                    <span className="text-[#6B7280] ml-1">vs yesterday</span>
                  </div>
                </div>
                <Badge variant="warning" className="p-2 rounded-full">
                  <ShoppingBag className="w-5 h-5" />
                </Badge>
              </div>
            </Card>

            {/* Today's Revenue */}
            <Card className="p-6">
              <div className="flex items-start justify-between">
                <div>
                  <p className="text-[#6B7280] text-sm font-medium mb-1">Today's Revenue</p>
                  <p className="text-3xl font-bold text-[#1F2937]">${(dashboardData.todayRevenue || 0).toFixed(2)}</p>
                  <div className="flex items-center mt-2 text-sm">
                    {(dashboardData.todayRevenueTrend || 0) >= 0 ? (
                      <>
                        <ArrowUpRight className="w-4 h-4 text-[#10B981] mr-1" />
                        <span className="text-[#10B981] font-medium">{dashboardData.todayRevenueTrend || 0}%</span>
                      </>
                    ) : (
                      <>
                        <ArrowDownRight className="w-4 h-4 text-[#EF4444] mr-1" />
                        <span className="text-[#EF4444] font-medium">{Math.abs(dashboardData.todayRevenueTrend || 0)}%</span>
                      </>
                    )}
                    <span className="text-[#6B7280] ml-1">vs yesterday</span>
                  </div>
                </div>
                <Badge variant="success" className="p-2 rounded-full">
                  <DollarSign className="w-5 h-5" />
                </Badge>
              </div>
            </Card>

            {/* Pending Orders */}
            <Card className="p-6">
              <div className="flex items-start justify-between">
                <div>
                  <p className="text-[#6B7280] text-sm font-medium mb-1">Pending Orders</p>
                  <p className="text-3xl font-bold text-[#1F2937]">{dashboardData.pendingOrders || 0}</p>
                  <p className="text-[#6B7280] text-sm mt-2">{dashboardData.completedOrders || 0} completed today</p>
                </div>
                <Badge variant="warning" className="p-2 rounded-full">
                  <AlertCircle className="w-5 h-5" />
                </Badge>
              </div>
            </Card>

            {/* Average Rating */}
            <Card className="p-6">
              <div className="flex items-start justify-between">
                <div>
                  <p className="text-[#6B7280] text-sm font-medium mb-1">Average Rating</p>
                  <p className="text-3xl font-bold text-[#1F2937]">{dashboardData.avgRating ? Number(dashboardData.avgRating).toFixed(1) : '0.0'}</p>
                  <div className="flex items-center mt-2 text-sm text-[#F59E0B]">
                    {[1, 2, 3, 4, 5].map((star) => (
                      <Star
                        key={star}
                        className={`w-4 h-4 ${star <= Math.round(dashboardData.avgRating || 0) ? 'fill-current' : 'text-gray-300'
                          }`}
                      />
                    ))}
                    <span className="text-[#6B7280] ml-2">({dashboardData.totalReviews || 0} reviews)</span>
                  </div>
                </div>
                <Badge variant="info" className="p-2 rounded-full">
                  <Star className="w-5 h-5" />
                </Badge>
              </div>
            </Card>
          </div>

          {/* Recent Orders Table */}
          <Card className="mb-8">
            <div className="p-6 border-b border-[#E5E7EB]">
              <h2 className="text-xl font-bold text-[#1F2937]">Recent Orders</h2>
            </div>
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
                  </tr>
                </thead>
                <tbody className="bg-white divide-y divide-[#E5E7EB]">
                  {(dashboardData.recentOrders || []).map((order) => (
                    <tr key={order.id} className="hover:bg-[#F9FAFB]">
                      <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-[#1F2937]">
                        #{order.id}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-[#6B7280]">
                        {order.customerName}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-[#6B7280]">
                        {order.items} items
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm font-medium text-[#1F2937]">
                        ${Number(order.total || 0).toFixed(2)}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        <Badge variant={getStatusBadgeVariant(order.status)}>
                          {order.status}
                        </Badge>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-sm text-[#6B7280]">
                        {order.time}
                      </td>
                    </tr>
                  ))}
                  {(!dashboardData.recentOrders || dashboardData.recentOrders.length === 0) && (
                    <tr>
                      <td colSpan="6" className="px-6 py-8 text-center text-[#6B7280]">
                        No recent orders found
                      </td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>
          </Card>

          {/* Revenue Chart */}
          <Card>
            <div className="p-6 border-b border-[#E5E7EB]">
              <h2 className="text-xl font-bold text-[#1F2937]">Revenue Trend (Last 7 Days)</h2>
            </div>
            <div className="p-6">
              <ResponsiveContainer width="100%" height={300}>
                <LineChart data={dashboardData.revenueData || []}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#E5E7EB" />
                  <XAxis
                    dataKey="name"
                    stroke="#6B7280"
                    style={{ fontSize: '12px' }}
                  />
                  <YAxis
                    stroke="#6B7280"
                    style={{ fontSize: '12px' }}
                    tickFormatter={(value) => `$${value}`}
                  />
                  <Tooltip
                    contentStyle={{
                      backgroundColor: '#FFFFFF',
                      border: '1px solid #E5E7EB',
                      borderRadius: '8px',
                      boxShadow: '0 4px 6px -1px rgb(0 0 0 / 0.1)'
                    }}
                    formatter={(value) => [`$${value}`, 'Revenue']}
                  />
                  <Line
                    type="monotone"
                    dataKey="value"
                    stroke="#FF6B35"
                    strokeWidth={3}
                    dot={{ fill: '#FF6B35', r: 4 }}
                    activeDot={{ r: 6 }}
                  />
                </LineChart>
              </ResponsiveContainer>
            </div>
          </Card>
        </div>
      </div>
    </div>
  );
}