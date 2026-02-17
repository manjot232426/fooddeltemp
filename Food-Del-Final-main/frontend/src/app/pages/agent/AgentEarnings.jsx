import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router';
import { DollarSign, TrendingUp, Package, Clock, Calendar } from 'lucide-react';
import { Card } from '../../components/Card';
import { AgentNav } from '../../components/AgentNav';
import agentService from '../../services/agentService';

export function AgentEarnings() {
  const navigate = useNavigate();
  const [earnings, setEarnings] = useState(null);
  const [deliveries, setDeliveries] = useState([]);
  const [loading, setLoading] = useState(true);
  const [timeRange, setTimeRange] = useState('week');

  useEffect(() => {
    loadEarnings();
  }, []);

  const loadEarnings = async () => {
    try {
      const user = JSON.parse(localStorage.getItem('currentUser') || 'null');
      if (!user || user.role !== 'AGENT') {
        navigate('/login');
        return;
      }

      const agentId = user.userId;

      // Load earnings data
      const earningsData = await agentService.getEarnings(agentId);
      setEarnings(earningsData);

      // Load delivery history
      const history = await agentService.getDeliveryHistory(agentId, 50);
      setDeliveries(history);

    } catch (error) {
      console.error('Error loading earnings:', error);
      setEarnings({
        todayEarnings: 0,
        todayDeliveries: 0,
        weekEarnings: 0,
        weekDeliveries: 0,
        monthEarnings: 0,
        monthDeliveries: 0,
        averageEarningsPerDelivery: 0
      });
    } finally {
      setLoading(false);
    }
  };

  // Calculate delivery fee (15% of order total + base fee of $3)
  const calculateDeliveryFee = (orderAmount) => {
    return 3 + (orderAmount * 0.15);
  };

  const getTotalEarnings = () => {
    if (!earnings) return 0;
    return timeRange === 'today' ? earnings.todayEarnings :
      timeRange === 'week' ? earnings.weekEarnings :
        earnings.monthEarnings;
  };

  const getDeliveriesCount = () => {
    if (!earnings) return 0;
    return timeRange === 'today' ? earnings.todayDeliveries :
      timeRange === 'week' ? earnings.weekDeliveries :
        earnings.monthDeliveries;
  };

  const getAverageEarning = () => {
    if (!earnings) return 0;
    return earnings.averageEarningsPerDelivery || 0;
  };

  const getTotalTime = () => {
    // Simulate total hours (in real app, track actual time)
    return getDeliveriesCount() * 0.5; // Average 30 mins per delivery
  };

  const getEarningsByDay = () => {
    const dayMap = {};
    deliveries.forEach(delivery => {
      if (!delivery.deliveredAt) return;
      const date = new Date(delivery.deliveredAt).toLocaleDateString('en-US', {
        month: 'short',
        day: 'numeric'
      });
      const earning = delivery.deliveryCost || 0;
      dayMap[date] = (dayMap[date] || 0) + earning;
    });
    return Object.entries(dayMap).slice(-7);
  };

  const statCards = [
    {
      title: 'Total Earnings',
      value: `$${getTotalEarnings().toFixed(2)}`,
      icon: DollarSign,
      color: 'text-green-600',
      bgColor: 'bg-green-50',
      change: '+12.5%'
    },
    {
      title: 'Deliveries',
      value: getDeliveriesCount(),
      icon: Package,
      color: 'text-blue-600',
      bgColor: 'bg-blue-50',
      change: '+8 this week'
    },
    {
      title: 'Avg per Delivery',
      value: `$${getAverageEarning().toFixed(2)}`,
      icon: TrendingUp,
      color: 'text-purple-600',
      bgColor: 'bg-purple-50',
      change: '+$0.50'
    },
    {
      title: 'Total Hours',
      value: `${getTotalTime().toFixed(1)}h`,
      icon: Clock,
      color: 'text-amber-600',
      bgColor: 'bg-amber-50',
      change: '+2h this week'
    }
  ];

  const formatDate = (dateString) => {
    if (!dateString) return 'N/A';
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  };

  if (loading || !earnings) {
    return (
      <div className="min-h-screen bg-[#F9FAFB]">
        <AgentNav />
        <div className="flex items-center justify-center h-screen">
          <div className="text-center">
            <div className="animate-spin rounded-full h-16 w-16 border-b-2 border-[#FF6B35] mx-auto mb-4"></div>
            <p className="text-[#6B7280]">Loading earnings...</p>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-[#F9FAFB]">
      <AgentNav />
      <div className="p-6">
        <div className="max-w-7xl mx-auto">
          {/* Header */}
          <div className="mb-8 flex justify-between items-center">
            <div>
              <h1 className="text-3xl font-bold text-[#1F2937] mb-2">Earnings</h1>
              <p className="text-[#6B7280]">Track your delivery earnings and performance</p>
            </div>
            <select
              value={timeRange}
              onChange={(e) => setTimeRange(e.target.value)}
              className="px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-[#FF6B35] focus:border-transparent"
            >
              <option value="today">Today</option>
              <option value="week">This Week</option>
              <option value="month">This Month</option>
              <option value="year">This Year</option>
            </select>
          </div>

          {/* Stats Cards */}
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
            {statCards.map((stat, index) => {
              const Icon = stat.icon;
              return (
                <Card key={index} className="hover:shadow-lg transition-shadow">
                  <div className="p-6">
                    <div className="flex items-center justify-between mb-4">
                      <div className={`${stat.bgColor} ${stat.color} p-3 rounded-lg`}>
                        <Icon size={24} />
                      </div>
                      <span className="text-sm text-green-600">{stat.change}</span>
                    </div>
                    <p className="text-[#6B7280] text-sm mb-1">{stat.title}</p>
                    <p className="text-2xl font-bold text-[#1F2937]">{stat.value}</p>
                  </div>
                </Card>
              );
            })}
          </div>

          <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
            {/* Earnings Chart */}
            <Card className="lg:col-span-2">
              <div className="p-6">
                <h2 className="text-xl font-bold text-[#1F2937] mb-6">Daily Earnings</h2>
                <div className="space-y-4">
                  {getEarningsByDay().map(([date, amount]) => (
                    <div key={date} className="flex items-center gap-4">
                      <div className="flex items-center gap-2 w-24">
                        <Calendar size={16} className="text-[#6B7280]" />
                        <span className="text-sm text-[#6B7280]">{date}</span>
                      </div>
                      <div className="flex-1">
                        <div className="w-full bg-gray-200 rounded-full h-8 relative overflow-hidden">
                          <div
                            className="bg-gradient-to-r from-[#FF6B35] to-[#FF8C5A] h-8 rounded-full flex items-center justify-end pr-3"
                            style={{
                              width: `${Math.min(100, (amount / getTotalEarnings()) * 100 * 7)}%`
                            }}
                          >
                            <span className="text-sm font-medium text-white">
                              ${amount.toFixed(2)}
                            </span>
                          </div>
                        </div>
                      </div>
                    </div>
                  ))}
                  {getEarningsByDay().length === 0 && (
                    <p className="text-center text-[#6B7280] py-8">No earnings data available</p>
                  )}
                </div>
              </div>
            </Card>

            {/* Quick Stats */}
            <Card>
              <div className="p-6">
                <h2 className="text-xl font-bold text-[#1F2937] mb-6">Performance</h2>
                <div className="space-y-6">
                  <div>
                    <div className="flex justify-between mb-2">
                      <span className="text-[#6B7280]">On-Time Rate</span>
                      <span className="font-medium text-[#1F2937]">95%</span>
                    </div>
                    <div className="w-full bg-gray-200 rounded-full h-2">
                      <div className="bg-green-600 h-2 rounded-full" style={{ width: '95%' }} />
                    </div>
                  </div>

                  <div>
                    <div className="flex justify-between mb-2">
                      <span className="text-[#6B7280]">Customer Rating</span>
                      <span className="font-medium text-[#1F2937]">4.8/5.0</span>
                    </div>
                    <div className="w-full bg-gray-200 rounded-full h-2">
                      <div className="bg-amber-400 h-2 rounded-full" style={{ width: '96%' }} />
                    </div>
                  </div>

                  <div>
                    <div className="flex justify-between mb-2">
                      <span className="text-[#6B7280]">Acceptance Rate</span>
                      <span className="font-medium text-[#1F2937]">88%</span>
                    </div>
                    <div className="w-full bg-gray-200 rounded-full h-2">
                      <div className="bg-blue-600 h-2 rounded-full" style={{ width: '88%' }} />
                    </div>
                  </div>
                </div>

                <div className="mt-6 pt-6 border-t border-gray-200">
                  <p className="text-sm text-[#6B7280] mb-3">This Week's Goal</p>
                  <div className="flex items-end gap-2 mb-2">
                    <span className="text-3xl font-bold text-[#FF6B35]">
                      ${getTotalEarnings().toFixed(0)}
                    </span>
                    <span className="text-[#6B7280] mb-1">/ $500</span>
                  </div>
                  <div className="w-full bg-gray-200 rounded-full h-3">
                    <div
                      className="bg-gradient-to-r from-[#FF6B35] to-[#FF8C5A] h-3 rounded-full"
                      style={{ width: `${Math.min(100, (getTotalEarnings() / 500) * 100)}%` }}
                    />
                  </div>
                </div>
              </div>
            </Card>
          </div>

          {/* Recent Deliveries */}
          <Card className="mt-6">
            <div className="p-6">
              <h2 className="text-xl font-bold text-[#1F2937] mb-6">Recent Deliveries</h2>
              <div className="overflow-x-auto">
                <table className="w-full">
                  <thead>
                    <tr className="border-b border-gray-200">
                      <th className="text-left py-3 px-4 text-sm font-medium text-[#6B7280]">Order ID</th>
                      <th className="text-left py-3 px-4 text-sm font-medium text-[#6B7280]">Restaurant</th>
                      <th className="text-left py-3 px-4 text-sm font-medium text-[#6B7280]">Date</th>
                      <th className="text-left py-3 px-4 text-sm font-medium text-[#6B7280]">Order Total</th>
                      <th className="text-left py-3 px-4 text-sm font-medium text-[#6B7280]">Your Earning</th>
                    </tr>
                  </thead>
                  <tbody>
                    {deliveries.slice(0, 10).map((delivery) => (
                      <tr key={delivery.id} className="border-b border-gray-100 hover:bg-gray-50">
                        <td className="py-4 px-4">
                          <span className="font-medium text-[#FF6B35]">#{delivery.orderId}</span>
                        </td>
                        <td className="py-4 px-4 text-[#1F2937]">
                          {delivery.pickupAddress?.split(',')[0] || 'Restaurant'}
                        </td>
                        <td className="py-4 px-4 text-[#6B7280] text-sm">
                          {formatDate(delivery.deliveredAt)}
                        </td>
                        <td className="py-4 px-4 text-[#1F2937]">
                          ${(delivery.deliveryCost * 5).toFixed(2)}
                        </td>
                        <td className="py-4 px-4">
                          <span className="font-medium text-green-600">
                            ${delivery.deliveryCost?.toFixed(2) || '0.00'}
                          </span>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
                {deliveries.length === 0 && (
                  <p className="text-center text-[#6B7280] py-8">No deliveries yet</p>
                )}
              </div>
            </div>
          </Card>
        </div>
      </div>
    </div>
  );
}
