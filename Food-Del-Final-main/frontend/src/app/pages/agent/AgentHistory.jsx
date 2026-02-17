import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router';
import { Calendar, DollarSign, Star, MapPin, Package, TrendingUp } from 'lucide-react';
import { Card } from '../../components/Card';
import { Badge } from '../../components/Badge';
import agentService from '../../services/agentService';

export function AgentHistory() {
  const navigate = useNavigate();
  const [dateRange, setDateRange] = useState('week'); // today, week, month
  const [deliveryHistory, setDeliveryHistory] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadHistory();
  }, []);

  const loadHistory = async () => {
    try {
      const user = JSON.parse(localStorage.getItem('currentUser') || 'null');
      if (!user || user.role !== 'AGENT') {
        navigate('/login');
        return;
      }

      const agentId = user.userId;
      const history = await agentService.getDeliveryHistory(agentId, 100);
      setDeliveryHistory(history);

    } catch (error) {
      console.error('Error loading history:', error);
    } finally {
      setLoading(false);
    }
  };

  const getEarningsSummary = () => {
    let filteredDeliveries = deliveryHistory.filter(d => d.status === 'DELIVERED');

    const now = new Date();
    const today = now.toISOString().split('T')[0];
    const weekAgo = new Date(now.getTime() - 7 * 24 * 60 * 60 * 1000);
    const monthAgo = new Date(now.getTime() - 30 * 24 * 60 * 60 * 1000);

    if (dateRange === 'today') {
      filteredDeliveries = filteredDeliveries.filter(d => {
        const deliveryDate = d.deliveredAt ? new Date(d.deliveredAt).toISOString().split('T')[0] : null;
        return deliveryDate === today;
      });
    } else if (dateRange === 'week') {
      filteredDeliveries = filteredDeliveries.filter(d => {
        const deliveryDate = d.deliveredAt ? new Date(d.deliveredAt) : null;
        return deliveryDate && deliveryDate >= weekAgo;
      });
    } else if (dateRange === 'month') {
      filteredDeliveries = filteredDeliveries.filter(d => {
        const deliveryDate = d.deliveredAt ? new Date(d.deliveredAt) : null;
        return deliveryDate && deliveryDate >= monthAgo;
      });
    }

    const totalEarnings = filteredDeliveries.reduce((sum, d) => sum + (d.deliveryCost || 0), 0);
    const totalDeliveries = filteredDeliveries.length;
    const avgEarnings = totalDeliveries > 0 ? totalEarnings / totalDeliveries : 0;
    const avgRating = 4.8; // TODO: Add rating endpoint

    return {
      totalEarnings,
      totalDeliveries,
      avgEarnings,
      avgRating
    };
  };

  const summary = getEarningsSummary();

  const getDisplayedDeliveries = () => {
    let filteredDeliveries = deliveryHistory.filter(d => d.status === 'DELIVERED');

    const now = new Date();
    const today = now.toISOString().split('T')[0];
    const weekAgo = new Date(now.getTime() - 7 * 24 * 60 * 60 * 1000);
    const monthAgo = new Date(now.getTime() - 30 * 24 * 60 * 60 * 1000);

    if (dateRange === 'today') {
      filteredDeliveries = filteredDeliveries.filter(d => {
        const deliveryDate = d.deliveredAt ? new Date(d.deliveredAt).toISOString().split('T')[0] : null;
        return deliveryDate === today;
      });
    } else if (dateRange === 'week') {
      filteredDeliveries = filteredDeliveries.filter(d => {
        const deliveryDate = d.deliveredAt ? new Date(d.deliveredAt) : null;
        return deliveryDate && deliveryDate >= weekAgo;
      });
    } else if (dateRange === 'month') {
      filteredDeliveries = filteredDeliveries.filter(d => {
        const deliveryDate = d.deliveredAt ? new Date(d.deliveredAt) : null;
        return deliveryDate && deliveryDate >= monthAgo;
      });
    }

    return filteredDeliveries;
  };

  const displayedDeliveries = getDisplayedDeliveries();

  if (loading) {
    return (
      <div className="min-h-screen bg-[#F9FAFB] flex items-center justify-center">
        <div className="text-center">
          <div className="w-16 h-16 border-4 border-[#FF6B35] border-t-transparent rounded-full animate-spin mx-auto mb-4"></div>
          <p className="text-[#6B7280]">Loading history...</p>
        </div>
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
              <h1 className="text-2xl sm:text-3xl font-bold">Delivery History</h1>
              <p className="text-[#E0E7FF] mt-1">View your past deliveries and earnings</p>
            </div>
            <nav className="hidden md:flex gap-4">
              <a href="/agent/queue" className="px-4 py-2 hover:bg-white/10 rounded-lg transition">
                Queue
              </a>
              <a href="/agent/active" className="px-4 py-2 hover:bg-white/10 rounded-lg transition">
                Active
              </a>
              <a href="/agent/history" className="px-4 py-2 bg-white/10 rounded-lg hover:bg-white/20 transition">
                History
              </a>
            </nav>
          </div>
        </div>
      </header>

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Date Range Filter */}
        <Card className="p-6 mb-6">
          <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
            <div className="flex items-center gap-2">
              <Calendar className="w-5 h-5 text-[#6B7280]" />
              <h2 className="text-lg font-bold text-[#1F2937]">Filter by Date</h2>
            </div>
            <div className="flex gap-2 flex-wrap">
              {['today', 'week', 'month'].map((range) => (
                <button
                  key={range}
                  onClick={() => setDateRange(range)}
                  className={`px-4 py-2 rounded-lg font-medium transition ${dateRange === range
                    ? 'bg-[#FF6B35] text-white'
                    : 'bg-[#F3F4F6] text-[#6B7280] hover:bg-[#E5E7EB]'
                    }`}
                >
                  {range === 'today' ? 'Today' : range === 'week' ? 'This Week' : 'This Month'}
                </button>
              ))}
            </div>
          </div>
        </Card>

        {/* Earnings Summary */}
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
          <Card className="p-6">
            <div className="flex items-start justify-between">
              <div>
                <p className="text-[#6B7280] text-sm font-medium mb-1">Total Earnings</p>
                <p className="text-3xl font-bold text-[#1F2937]">${summary.totalEarnings.toFixed(2)}</p>
              </div>
              <div className="bg-[#D1FAE5] p-3 rounded-lg">
                <DollarSign className="w-6 h-6 text-[#10B981]" />
              </div>
            </div>
          </Card>

          <Card className="p-6">
            <div className="flex items-start justify-between">
              <div>
                <p className="text-[#6B7280] text-sm font-medium mb-1">Total Deliveries</p>
                <p className="text-3xl font-bold text-[#1F2937]">{summary.totalDeliveries}</p>
              </div>
              <div className="bg-[#DBEAFE] p-3 rounded-lg">
                <Package className="w-6 h-6 text-[#004E89]" />
              </div>
            </div>
          </Card>

          <Card className="p-6">
            <div className="flex items-start justify-between">
              <div>
                <p className="text-[#6B7280] text-sm font-medium mb-1">Avg. per Delivery</p>
                <p className="text-3xl font-bold text-[#1F2937]">${summary.avgEarnings.toFixed(2)}</p>
              </div>
              <div className="bg-[#FEF3C7] p-3 rounded-lg">
                <TrendingUp className="w-6 h-6 text-[#FBBF24]" />
              </div>
            </div>
          </Card>

          <Card className="p-6">
            <div className="flex items-start justify-between">
              <div>
                <p className="text-[#6B7280] text-sm font-medium mb-1">Avg. Rating</p>
                <p className="text-3xl font-bold text-[#1F2937]">{summary.avgRating.toFixed(1)}</p>
                <div className="flex items-center mt-2">
                  {[...Array(5)].map((_, i) => (
                    <Star
                      key={i}
                      className={`w-4 h-4 ${i < Math.floor(summary.avgRating) ? 'fill-[#FBBF24] text-[#FBBF24]' : 'text-[#D1D5DB]'}`}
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

        {/* Delivery History List */}
        <Card>
          <div className="p-6 border-b border-[#E5E7EB]">
            <h2 className="text-xl font-bold text-[#1F2937]">
              Delivery Records ({displayedDeliveries.length})
            </h2>
          </div>

          <div className="divide-y divide-[#E5E7EB]">
            {displayedDeliveries.map((delivery) => {
              const deliveryDate = delivery.deliveredAt ? new Date(delivery.deliveredAt) : null;
              const dateStr = deliveryDate ? deliveryDate.toLocaleDateString('en-US', {
                year: 'numeric',
                month: 'short',
                day: 'numeric'
              }) : 'N/A';
              const timeStr = deliveryDate ? deliveryDate.toLocaleTimeString('en-US', {
                hour: 'numeric',
                minute: '2-digit'
              }) : 'N/A';

              return (
                <div key={delivery.id} className="p-6 hover:bg-[#F9FAFB] transition">
                  <div className="flex flex-col lg:flex-row lg:items-center justify-between gap-4">
                    {/* Left Section */}
                    <div className="flex-1">
                      <div className="flex items-start gap-4">
                        <div className="bg-[#FF6B35]/10 p-3 rounded-lg">
                          <Package className="w-6 h-6 text-[#FF6B35]" />
                        </div>
                        <div className="flex-1">
                          <div className="flex flex-wrap items-center gap-2 mb-2">
                            <h3 className="font-bold text-[#1F2937]">Delivery #{delivery.orderId}</h3>
                            <Badge variant="success">COMPLETED</Badge>
                          </div>
                          <div className="space-y-1 text-sm">
                            <div className="flex items-center text-[#6B7280]">
                              <Calendar className="w-4 h-4 mr-2" />
                              <span>{dateStr} at {timeStr}</span>
                            </div>
                            <div className="flex items-start text-[#6B7280]">
                              <MapPin className="w-4 h-4 mr-2 mt-0.5 flex-shrink-0" />
                              <div>
                                <p className="font-medium text-[#1F2937]">{delivery.pickupAddress?.split(',')[0] || 'Restaurant'}</p>
                                <p>→ Customer</p>
                                <p className="text-xs">{delivery.deliveryAddress}</p>
                              </div>
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>

                    {/* Right Section */}
                    <div className="flex items-center gap-6 lg:gap-8">
                      {/* Distance */}
                      <div className="text-center">
                        <p className="text-xs text-[#6B7280] mb-1">Distance</p>
                        <p className="font-bold text-[#1F2937]">{delivery.distanceKm?.toFixed(1) || '0.0'} km</p>
                      </div>

                      {/* Rating */}
                      <div className="text-center">
                        <p className="text-xs text-[#6B7280] mb-1">Rating</p>
                        <div className="flex items-center gap-1">
                          <Star className="w-4 h-4 fill-[#FBBF24] text-[#FBBF24]" />
                          <span className="font-bold text-[#1F2937]">5</span>
                        </div>
                      </div>

                      {/* Earnings */}
                      <div className="text-center">
                        <p className="text-xs text-[#6B7280] mb-1">Earned</p>
                        <p className="text-lg font-bold text-[#10B981]">
                          ${delivery.deliveryCost?.toFixed(2) || '0.00'}
                        </p>
                      </div>
                    </div>
                  </div>
                </div>
              );
            })}
          </div>

          {/* Empty State */}
          {displayedDeliveries.length === 0 && (
            <div className="p-12 text-center">
              <div className="max-w-md mx-auto">
                <div className="bg-[#F3F4F6] w-16 h-16 rounded-full flex items-center justify-center mx-auto mb-4">
                  <Package className="w-8 h-8 text-[#6B7280]" />
                </div>
                <h3 className="text-xl font-bold text-[#1F2937] mb-2">No Deliveries Found</h3>
                <p className="text-[#6B7280]">
                  You haven't completed any deliveries in this time period
                </p>
              </div>
            </div>
          )}
        </Card>
      </main>
    </div>
  );
}