import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router';
import {
  MapPin,
  DollarSign,
  Package,
  Clock,
  Star,
  Navigation,
  CheckCircle,
  ArrowRight,
  Activity,
  Phone
} from 'lucide-react';
import { Card } from '../../components/Card';
import { Button } from '../../components/Button';
import { Badge } from '../../components/Badge';
import { AgentNav } from '../../components/AgentNav';
import agentService from '../../services/agentService';

export function AgentDashboard() {
  const navigate = useNavigate();
  const [agentStatus, setAgentStatus] = useState('AVAILABLE');
  const [loading, setLoading] = useState(true);
  const [todayStats, setTodayStats] = useState(null);
  const [activeDelivery, setActiveDelivery] = useState(null);
  const [availableOrders, setAvailableOrders] = useState([]);

  useEffect(() => {
    loadDashboardData();
  }, []);

  const loadDashboardData = async () => {
    try {
      // Get current user (agent)
      const user = JSON.parse(localStorage.getItem('currentUser') || 'null');
      if (!user || user.role !== 'AGENT') {
        navigate('/login');
        return;
      }

      const agentId = user.userId;

      // Load earnings and stats
      const earningsData = await agentService.getEarnings(agentId);

      // Calculate hours from deliveries (estimate: 30 min per delivery)
      const estimatedHours = (earningsData.todayDeliveries * 0.5).toFixed(1);

      setTodayStats({
        deliveries: earningsData.todayDeliveries || 0,
        earnings: earningsData.todayEarnings || 0,
        avgRating: 4.8, // Default rating until backend implements rating system
        hours: parseFloat(estimatedHours) || 0
      });

      // Load active deliveries with enriched data
      const activeDeliveries = await agentService.getActiveDeliveries(agentId);
      if (activeDeliveries && activeDeliveries.length > 0) {
        const active = activeDeliveries[0];
        setActiveDelivery({
          id: active.id,
          orderId: active.orderId,
          restaurantName: active.restaurantName || active.restaurant?.name || 'Restaurant',
          restaurantAddress: active.pickupAddress,
          customerName: active.customerName || active.order?.customerName || 'Customer',
          customerAddress: active.deliveryAddress,
          customerPhone: active.customerPhone || active.order?.phone || 'N/A',
          status: active.status,
          deliveryFee: active.deliveryCost,
          estimatedDelivery: active.assignedAt ? new Date(active.assignedAt).toLocaleTimeString('en-US', {
            hour: 'numeric',
            minute: '2-digit'
          }) : 'N/A'
        });
      }

      // Available orders would come from a separate endpoint
      // For now, show empty state until backend implements unassigned deliveries endpoint
      setAvailableOrders([]);

    } catch (error) {
      console.error('Error loading dashboard:', error);
      // Show empty state on error
      setTodayStats({
        deliveries: 0,
        earnings: 0,
        avgRating: 0,
        hours: 0
      });
    } finally {
      setLoading(false);
    }
  };

  const handleAcceptOrder = (orderId) => {
    navigate('/agent/active');
  };

  const handleContinueDelivery = () => {
    navigate('/agent/active');
  };

  const toggleStatus = async () => {
    try {
      const user = JSON.parse(localStorage.getItem('currentUser') || 'null');
      if (!user) return;

      const newStatus = agentStatus === 'AVAILABLE' ? 'OFFLINE' : 'AVAILABLE';
      await agentService.toggleStatus(user.userId, newStatus);
      setAgentStatus(newStatus);
    } catch (error) {
      console.error('Error toggling status:', error);
      alert('Failed to update status. Please try again.');
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-[#F9FAFB]">
        <AgentNav />
        <div className="flex items-center justify-center h-[calc(100vh-64px)]">
          <div className="text-center">
            <div className="w-16 h-16 border-4 border-[#FF6B35] border-t-transparent rounded-full animate-spin mx-auto mb-4"></div>
            <p className="text-[#6B7280]">Loading dashboard...</p>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-[#F9FAFB]">
      <AgentNav />

      <div className="max-w-6xl mx-auto px-4 py-8 sm:px-6 lg:px-8">
        {/* Header */}
        <div className="mb-8">
          <div className="flex items-center justify-between">
            <div>
              <h1 className="text-3xl font-bold text-[#004E89]">Dashboard</h1>
              <p className="text-[#6B7280] mt-1">Welcome back!</p>
            </div>

            <div className="flex items-center gap-3">
              <div className={`flex items-center gap-2 px-4 py-2 rounded-full ${agentStatus === 'AVAILABLE' ? 'bg-[#D1FAE5]' : 'bg-[#F3F4F6]'
                }`}>
                <Activity className={`w-4 h-4 ${agentStatus === 'AVAILABLE' ? 'text-[#10B981]' : 'text-[#6B7280]'
                  }`} />
                <span className={`text-sm font-medium ${agentStatus === 'AVAILABLE' ? 'text-[#10B981]' : 'text-[#6B7280]'
                  }`}>
                  {agentStatus === 'AVAILABLE' ? 'Online' : 'Offline'}
                </span>
              </div>
              <Button
                onClick={toggleStatus}
                size="sm"
                className={agentStatus === 'AVAILABLE' ? 'bg-[#6B7280]' : 'bg-[#10B981]'}
              >
                {agentStatus === 'AVAILABLE' ? 'Go Offline' : 'Go Online'}
              </Button>
            </div>
          </div>
        </div>

        {/* Active Delivery */}
        {activeDelivery && (
          <Card className="mb-8 border-l-4 border-l-[#FF6B35]">
            <div className="flex items-center justify-between mb-4">
              <div className="flex items-center gap-3">
                <div className="bg-[#FF6B35] p-2.5 rounded-lg">
                  <Package className="w-5 h-5 text-white" />
                </div>
                <div>
                  <h3 className="font-semibold text-[#374151]">Active Delivery</h3>
                  <p className="text-sm text-[#6B7280]">Order #{activeDelivery.id}</p>
                </div>
              </div>
              <Badge className="bg-[#DBEAFE] text-[#1E40AF] border-0">
                {activeDelivery.status === 'PICKED_UP' ? 'Delivering' : 'Picking Up'}
              </Badge>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-4 mb-4">
              <div className="space-y-1">
                <p className="text-xs text-[#6B7280]">From</p>
                <p className="font-medium text-[#374151]">{activeDelivery.restaurantName}</p>
                <p className="text-sm text-[#6B7280] select-none">{activeDelivery.restaurantAddress}</p>
              </div>
              <div className="space-y-1">
                <p className="text-xs text-[#6B7280]">To</p>
                <p className="font-medium text-[#374151]">{activeDelivery.customerName}</p>
                <p className="text-sm text-[#6B7280] select-none">{activeDelivery.customerAddress}</p>
              </div>
            </div>

            <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 pt-4 border-t border-[#E5E7EB]">
              <div className="flex items-center gap-6 text-sm">
                <div className="flex items-center gap-2">
                  <Clock className="w-4 h-4 text-[#6B7280]" />
                  <span className="text-[#374151]">Est. {activeDelivery.estimatedDelivery}</span>
                </div>
                <div className="flex items-center gap-2">
                  <DollarSign className="w-4 h-4 text-[#10B981]" />
                  <span className="font-semibold text-[#10B981]">
                    ${activeDelivery.deliveryFee.toFixed(2)}
                  </span>
                </div>
              </div>
              <div className="flex gap-2">
                <Button
                  variant="outline"
                  size="sm"
                  className="border-[#E5E7EB]"
                >
                  <Phone className="w-4 h-4" />
                </Button>
                <Button
                  onClick={handleContinueDelivery}
                  size="sm"
                  className="bg-[#FF6B35]"
                >
                  Continue
                  <ArrowRight className="w-4 h-4 ml-2" />
                </Button>
              </div>
            </div>
          </Card>
        )}

        {/* Stats */}
        <div className="grid grid-cols-2 lg:grid-cols-4 gap-4 mb-8">
          <Card className="text-center">
            <div className="inline-flex items-center justify-center w-12 h-12 bg-[#DBEAFE] rounded-full mb-3">
              <Package className="w-6 h-6 text-[#004E89]" />
            </div>
            <p className="text-2xl font-bold text-[#004E89] mb-1">{todayStats.deliveries}</p>
            <p className="text-sm text-[#6B7280]">Deliveries Today</p>
          </Card>

          <Card className="text-center">
            <div className="inline-flex items-center justify-center w-12 h-12 bg-[#D1FAE5] rounded-full mb-3">
              <DollarSign className="w-6 h-6 text-[#10B981]" />
            </div>
            <p className="text-2xl font-bold text-[#10B981] mb-1">${todayStats.earnings.toFixed(2)}</p>
            <p className="text-sm text-[#6B7280]">Earnings Today</p>
          </Card>

          <Card className="text-center">
            <div className="inline-flex items-center justify-center w-12 h-12 bg-[#FEF3C7] rounded-full mb-3">
              <Star className="w-6 h-6 text-[#F59E0B]" />
            </div>
            <p className="text-2xl font-bold text-[#F59E0B] mb-1">{todayStats.avgRating}</p>
            <p className="text-sm text-[#6B7280]">Average Rating</p>
          </Card>

          <Card className="text-center">
            <div className="inline-flex items-center justify-center w-12 h-12 bg-[#E0E7FF] rounded-full mb-3">
              <Clock className="w-6 h-6 text-[#6366F1]" />
            </div>
            <p className="text-2xl font-bold text-[#6366F1] mb-1">{todayStats.hours}h</p>
            <p className="text-sm text-[#6B7280]">Active Hours</p>
          </Card>
        </div>

        {/* Available Orders */}
        <Card>
          <div className="flex items-center justify-between mb-6">
            <h2 className="text-xl font-semibold text-[#374151]">Available Orders</h2>
            <Button
              onClick={() => navigate('/agent/queue')}
              variant="ghost"
              size="sm"
              className="text-[#FF6B35] hover:text-[#FF6B35]"
            >
              View All
              <ArrowRight className="w-4 h-4 ml-1" />
            </Button>
          </div>

          {availableOrders.length === 0 ? (
            <div className="text-center py-12">
              <div className="inline-flex items-center justify-center w-16 h-16 bg-[#F3F4F6] rounded-full mb-4">
                <Package className="w-8 h-8 text-[#9CA3AF]" />
              </div>
              <p className="text-[#6B7280] mb-1">No available orders</p>
              <p className="text-sm text-[#9CA3AF]">Check back soon for new deliveries</p>
            </div>
          ) : (
            <div className="space-y-3">
              {availableOrders.map((order) => (
                <div
                  key={order.id}
                  className="flex items-center justify-between p-4 border border-[#E5E7EB] rounded-lg hover:border-[#FF6B35] hover:bg-[#FFF5F2] transition-all"
                >
                  <div className="flex-1">
                    <h3 className="font-semibold text-[#374151] mb-2">
                      {order.restaurantName}
                    </h3>
                    <div className="flex items-center gap-4 text-sm text-[#6B7280]">
                      <span className="flex items-center gap-1">
                        <MapPin className="w-4 h-4" />
                        {order.distance} km
                      </span>
                      <span className="flex items-center gap-1">
                        <Clock className="w-4 h-4" />
                        ~{order.estimatedTime} min
                      </span>
                      <span className="font-semibold text-[#10B981]">
                        ${order.deliveryFee.toFixed(2)}
                      </span>
                    </div>
                  </div>
                  <Button
                    onClick={() => handleAcceptOrder(order.id)}
                    className="bg-[#FF6B35] hover:bg-[#FF6B35]/90"
                    size="sm"
                  >
                    Accept
                  </Button>
                </div>
              ))}
            </div>
          )}
        </Card>

        {/* Quick Links */}
        <div className="grid grid-cols-2 lg:grid-cols-4 gap-4 mt-8">
          <button
            onClick={() => navigate('/agent/queue')}
            className="p-4 text-left rounded-lg border border-[#E5E7EB] hover:border-[#FF6B35] hover:bg-white transition-all"
          >
            <Package className="w-6 h-6 text-[#FF6B35] mb-2" />
            <p className="font-medium text-[#374151] text-sm">View Queue</p>
          </button>

          <button
            onClick={() => navigate('/agent/history')}
            className="p-4 text-left rounded-lg border border-[#E5E7EB] hover:border-[#004E89] hover:bg-white transition-all"
          >
            <CheckCircle className="w-6 h-6 text-[#004E89] mb-2" />
            <p className="font-medium text-[#374151] text-sm">History</p>
          </button>

          <button
            onClick={() => navigate('/agent/earnings')}
            className="p-4 text-left rounded-lg border border-[#E5E7EB] hover:border-[#10B981] hover:bg-white transition-all"
          >
            <DollarSign className="w-6 h-6 text-[#10B981] mb-2" />
            <p className="font-medium text-[#374151] text-sm">Earnings</p>
          </button>

          <button
            onClick={() => navigate('/agent/active')}
            className="p-4 text-left rounded-lg border border-[#E5E7EB] hover:border-[#6366F1] hover:bg-white transition-all"
          >
            <Navigation className="w-6 h-6 text-[#6366F1] mb-2" />
            <p className="font-medium text-[#374151] text-sm">Navigate</p>
          </button>
        </div>
      </div>
    </div>
  );
}