import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router';
import { MapPin, DollarSign, Navigation, TrendingUp, Star, Package } from 'lucide-react';
import { Card } from '../../components/Card';
import { Button } from '../../components/Button';
import { Badge } from '../../components/Badge';
import agentService from '../../services/agentService';

export function AgentQueue() {
  const navigate = useNavigate();
  const [agentStatus, setAgentStatus] = useState('AVAILABLE');
  const [todayStats, setTodayStats] = useState(null);
  const [availableDeliveries, setAvailableDeliveries] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadQueueData();
  }, []);

  const loadQueueData = async () => {
    try {
      const user = JSON.parse(localStorage.getItem('currentUser') || 'null');
      if (!user || user.role !== 'AGENT') {
        navigate('/login');
        return;
      }

      const agentId = user.userId;

      // Load earnings and stats
      const earningsData = await agentService.getEarnings(agentId);
      setTodayStats({
        deliveriesCompleted: earningsData.todayDeliveries || 0,
        earningsToday: earningsData.todayEarnings || 0,
        avgRating: 4.8 // TODO: Add rating endpoint
      });

      // TODO: Load available deliveries from delivery service
      // For now, show empty state
      setAvailableDeliveries([]);

    } catch (error) {
      console.error('Error loading queue data:', error);
      setTodayStats({
        deliveriesCompleted: 0,
        earningsToday: 0,
        avgRating: 0
      });
    } finally {
      setLoading(false);
    }
  };

  const toggleAgentStatus = async () => {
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

  const acceptDelivery = async (deliveryId) => {
    try {
      const user = JSON.parse(localStorage.getItem('currentUser') || 'null');
      if (!user) return;

      await agentService.acceptDelivery(user.userId, deliveryId);
      navigate(`/agent/active?id=${deliveryId}`);
    } catch (error) {
      console.error('Error accepting delivery:', error);
      alert('Failed to accept delivery. Please try again.');
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-[#F9FAFB] flex items-center justify-center">
        <div className="text-[#6B7280]">Loading...</div>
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
              <h1 className="text-2xl sm:text-3xl font-bold">Delivery Dashboard</h1>
              <p className="text-[#E0E7FF] mt-1">Accept deliveries and track your earnings</p>
            </div>
            <nav className="hidden md:flex gap-4">
              <a href="/agent/queue" className="px-4 py-2 bg-white/10 rounded-lg hover:bg-white/20 transition">
                Queue
              </a>
              <a href="/agent/active" className="px-4 py-2 hover:bg-white/10 rounded-lg transition">
                Active
              </a>
              <a href="/agent/history" className="px-4 py-2 hover:bg-white/10 rounded-lg transition">
                History
              </a>
            </nav>
          </div>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Agent Status Toggle */}
        <Card className="p-6 mb-8">
          <div className="flex flex-col sm:flex-row items-center justify-between gap-4">
            <div>
              <h2 className="text-xl font-bold text-[#1F2937] mb-2">Your Status</h2>
              <p className="text-[#6B7280]">
                {agentStatus === 'AVAILABLE'
                  ? 'You are online and can receive delivery requests'
                  : 'You are offline and will not receive delivery requests'}
              </p>
            </div>
            <div className="flex flex-col items-center gap-3">
              <label className="relative inline-flex items-center cursor-pointer">
                <input
                  type="checkbox"
                  checked={agentStatus === 'AVAILABLE'}
                  onChange={toggleAgentStatus}
                  className="sr-only peer"
                />
                <div className="w-20 h-10 bg-[#D1D5DB] peer-focus:outline-none peer-focus:ring-4 peer-focus:ring-[#DBEAFE] rounded-full peer peer-checked:after:translate-x-full rtl:peer-checked:after:-translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[4px] after:start-[4px] after:bg-white after:border-[#D1D5DB] after:border after:rounded-full after:h-8 after:w-8 after:transition-all peer-checked:bg-[#10B981]"></div>
              </label>
              <Badge variant={agentStatus === 'AVAILABLE' ? 'success' : 'default'} className="text-base px-4 py-1">
                {agentStatus}
              </Badge>
            </div>
          </div>
        </Card>

        {/* Today's Stats */}
        <div className="grid grid-cols-1 sm:grid-cols-3 gap-6 mb-8">
          <Card className="p-6">
            <div className="flex items-start justify-between">
              <div>
                <p className="text-[#6B7280] text-sm font-medium mb-1">Deliveries Completed</p>
                <p className="text-3xl font-bold text-[#1F2937]">{todayStats.deliveriesCompleted}</p>
                <p className="text-sm text-[#10B981] mt-2">Today</p>
              </div>
              <div className="bg-[#DBEAFE] p-3 rounded-lg">
                <Package className="w-6 h-6 text-[#004E89]" />
              </div>
            </div>
          </Card>

          <Card className="p-6">
            <div className="flex items-start justify-between">
              <div>
                <p className="text-[#6B7280] text-sm font-medium mb-1">Earnings Today</p>
                <p className="text-3xl font-bold text-[#1F2937]">${todayStats.earningsToday.toFixed(2)}</p>
                <p className="text-sm text-[#10B981] mt-2">
                  Avg ${(todayStats.earningsToday / todayStats.deliveriesCompleted).toFixed(2)}/delivery
                </p>
              </div>
              <div className="bg-[#D1FAE5] p-3 rounded-lg">
                <DollarSign className="w-6 h-6 text-[#10B981]" />
              </div>
            </div>
          </Card>

          <Card className="p-6">
            <div className="flex items-start justify-between">
              <div>
                <p className="text-[#6B7280] text-sm font-medium mb-1">Average Rating</p>
                <p className="text-3xl font-bold text-[#1F2937]">{todayStats.avgRating}</p>
                <div className="flex items-center mt-2">
                  {[...Array(5)].map((_, i) => (
                    <Star
                      key={i}
                      className={`w-4 h-4 ${i < Math.floor(todayStats.avgRating) ? 'fill-[#FBBF24] text-[#FBBF24]' : 'text-[#D1D5DB]'}`}
                    />
                  ))}
                </div>
              </div>
              <div className="bg-[#FEF3C7] p-3 rounded-lg">
                <Star className="w-6 h-6 text-[#FBBF24]" />
              </div>
            </div>
          </Card>
        </div>

        {/* Available Deliveries */}
        <div className="mb-6">
          <h2 className="text-2xl font-bold text-[#1F2937] mb-4">
            Available Deliveries ({availableDeliveries.length})
          </h2>
        </div>

        {agentStatus === 'OFFLINE' && (
          <Card className="p-8 text-center mb-6 bg-[#FEF3C7]">
            <p className="text-[#92400E] font-medium">
              You are currently offline. Turn on your status to see available deliveries.
            </p>
          </Card>
        )}

        {agentStatus === 'AVAILABLE' && availableDeliveries.length === 0 && (
          <Card className="p-12 text-center">
            <div className="max-w-md mx-auto">
              <div className="bg-[#F3F4F6] w-16 h-16 rounded-full flex items-center justify-center mx-auto mb-4">
                <Package className="w-8 h-8 text-[#6B7280]" />
              </div>
              <h3 className="text-xl font-bold text-[#1F2937] mb-2">No Deliveries Available</h3>
              <p className="text-[#6B7280]">
                Check back soon for new delivery requests
              </p>
            </div>
          </Card>
        )}

        {agentStatus === 'AVAILABLE' && (
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            {availableDeliveries.map((delivery) => (
              <Card key={delivery.id} className="p-6 hover:shadow-lg transition">
                <div className="flex justify-between items-start mb-4">
                  <div>
                    <h3 className="text-lg font-bold text-[#1F2937] mb-1">
                      Delivery #{delivery.id}
                    </h3>
                    <Badge variant="info">{delivery.items} items</Badge>
                  </div>
                  <div className="text-right">
                    <p className="text-2xl font-bold text-[#10B981]">
                      ${delivery.deliveryFee.toFixed(2)}
                    </p>
                    <p className="text-xs text-[#6B7280]">Delivery fee</p>
                  </div>
                </div>

                <div className="space-y-3 mb-6">
                  {/* Pickup */}
                  <div className="flex items-start">
                    <div className="bg-[#FF6B35] p-2 rounded-lg mr-3 mt-0.5">
                      <MapPin className="w-4 h-4 text-white" />
                    </div>
                    <div className="flex-1">
                      <p className="text-sm font-medium text-[#6B7280]">Pickup</p>
                      <p className="font-medium text-[#1F2937]">{delivery.restaurantName}</p>
                      <p className="text-sm text-[#6B7280]">{delivery.restaurantAddress}</p>
                    </div>
                  </div>

                  {/* Dropoff */}
                  <div className="flex items-start">
                    <div className="bg-[#10B981] p-2 rounded-lg mr-3 mt-0.5">
                      <MapPin className="w-4 h-4 text-white" />
                    </div>
                    <div className="flex-1">
                      <p className="text-sm font-medium text-[#6B7280]">Dropoff</p>
                      <p className="font-medium text-[#1F2937]">Customer Location</p>
                      <p className="text-sm text-[#6B7280]">{delivery.customerAddress}</p>
                    </div>
                  </div>

                  {/* Distance & Time */}
                  <div className="flex items-center justify-between pt-3 border-t border-[#E5E7EB]">
                    <div className="flex items-center text-sm text-[#6B7280]">
                      <Navigation className="w-4 h-4 mr-1" />
                      <span>{delivery.distance} km</span>
                    </div>
                    <div className="flex items-center text-sm text-[#6B7280]">
                      <TrendingUp className="w-4 h-4 mr-1" />
                      <span>~{delivery.estimatedTime} mins</span>
                    </div>
                  </div>
                </div>

                <Button
                  onClick={() => acceptDelivery(delivery.id)}
                  className="w-full bg-[#10B981] hover:bg-[#059669] text-white text-lg py-3"
                >
                  Accept Delivery
                </Button>
              </Card>
            ))}
          </div>
        )}
      </main>
    </div>
  );
}