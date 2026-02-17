import { useState, useEffect } from 'react';
import { Users, Store, ShoppingBag, DollarSign, Activity, CheckCircle, AlertTriangle, XCircle } from 'lucide-react';
import { Card } from '../../components/Card';
import { Badge } from '../../components/Badge';
import { AdminNav } from '../../components/AdminNav';
import adminService from '../../services/adminService';
import { toast } from 'sonner';

export function AdminDashboard() {
  const [stats, setStats] = useState(null);
  const [health, setHealth] = useState([]);
  const [activity, setActivity] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadDashboardData();
  }, []);

  const loadDashboardData = async () => {
    try {
      const [statsData, healthData] = await Promise.all([
        adminService.getStats(),
        adminService.getHealth()
      ]);

      setStats(statsData);
      setHealth(healthData.services || []);
      setActivity(statsData.recentActivity || []);
    } catch (error) {
      console.error('Error loading dashboard:', error);
      toast.error('Failed to load dashboard data');
    } finally {
      setLoading(false);
    }
  };

  const getSystemHealth = () => {
    if (!health.length) return 'HEALTHY';
    const hasError = health.some(s => s.status === 'ERROR');
    const hasWarning = health.some(s => s.status === 'WARNING');
    if (hasError) return 'ERROR';
    if (hasWarning) return 'WARNING';
    return 'HEALTHY';
  };

  const systemHealth = getSystemHealth();

  const statCards = [
    {
      title: 'Total Users',
      value: stats?.totalUsers || 0,
      icon: Users,
      color: 'text-blue-600',
      bgColor: 'bg-blue-50'
    },
    {
      title: 'Total Restaurants',
      value: stats?.totalRestaurants || 0,
      icon: Store,
      color: 'text-purple-600',
      bgColor: 'bg-purple-50'
    },
    {
      title: 'Active Orders',
      value: stats?.activeOrders || 0,
      icon: ShoppingBag,
      color: 'text-amber-600',
      bgColor: 'bg-amber-50'
    },
    {
      title: 'Total Revenue',
      value: `$${(stats?.totalRevenue || 0).toLocaleString()}`,
      icon: DollarSign,
      color: 'text-green-600',
      bgColor: 'bg-green-50'
    },
    {
      title: 'System Health',
      value: systemHealth,
      icon: Activity,
      color: systemHealth === 'HEALTHY' ? 'text-green-600' : systemHealth === 'WARNING' ? 'text-amber-600' : 'text-red-600',
      bgColor: systemHealth === 'HEALTHY' ? 'bg-green-50' : systemHealth === 'WARNING' ? 'bg-amber-50' : 'bg-red-50'
    }
  ];

  const getActivityIcon = (type) => {
    switch (type) {
      case 'ORDER': return '📦';
      case 'USER': return '👤';
      case 'RESTAURANT': return '🏪';
      case 'PAYMENT': return '💳';
      case 'AGENT': return '🚴';
      default: return '📌';
    }
  };

  const getStatusIcon = (status) => {
    switch (status) {
      case 'HEALTHY': return <CheckCircle className="text-green-600" size={20} />;
      case 'WARNING': return <AlertTriangle className="text-amber-600" size={20} />;
      case 'ERROR': return <XCircle className="text-red-600" size={20} />;
      default: return null;
    }
  };

  const getStatusBadge = (status) => {
    switch (status) {
      case 'HEALTHY': return <Badge variant="success">Healthy</Badge>;
      case 'WARNING': return <Badge variant="warning">Warning</Badge>;
      case 'ERROR': return <Badge variant="error">Error</Badge>;
      default: return <Badge>Unknown</Badge>;
    }
  };

  const formatTimestamp = (timestamp) => {
    const date = new Date(timestamp);
    return date.toLocaleTimeString('en-US', {
      hour: '2-digit',
      minute: '2-digit'
    });
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-[#F9FAFB] flex items-center justify-center">
        <div className="text-center">
          <div className="animate-spin rounded-full h-16 w-16 border-b-2 border-[#FF6B35] mx-auto mb-4"></div>
          <p className="text-[#6B7280]">Loading dashboard...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-[#F9FAFB]">
      <AdminNav />
      <div className="p-6">
        <div className="max-w-7xl mx-auto">
          {/* Header */}
          <div className="mb-8">
            <h1 className="text-3xl font-bold text-[#1F2937] mb-2">Admin Dashboard</h1>
            <p className="text-[#6B7280]">System overview and monitoring</p>
          </div>

          {/* Stats Cards */}
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-5 gap-6 mb-8">
            {statCards.map((stat, index) => {
              const Icon = stat.icon;
              return (
                <Card key={index} className="hover:shadow-lg transition-shadow">
                  <div className="p-6">
                    <div className="flex items-center justify-between mb-4">
                      <div className={`${stat.bgColor} ${stat.color} p-3 rounded-lg`}>
                        <Icon size={24} />
                      </div>
                    </div>
                    <p className="text-[#6B7280] text-sm mb-1">{stat.title}</p>
                    <p className="text-2xl font-bold text-[#1F2937]">{stat.value}</p>
                  </div>
                </Card>
              );
            })}
          </div>

          <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
            {/* Service Health */}
            <div className="lg:col-span-2">
              <Card>
                <div className="p-6">
                  <h2 className="text-xl font-bold text-[#1F2937] mb-6">Service Health Status</h2>
                  <div className="overflow-x-auto">
                    <table className="w-full">
                      <thead>
                        <tr className="border-b border-gray-200">
                          <th className="text-left py-3 px-4 text-sm font-medium text-[#6B7280]">Service Name</th>
                          <th className="text-left py-3 px-4 text-sm font-medium text-[#6B7280]">Status</th>
                          <th className="text-left py-3 px-4 text-sm font-medium text-[#6B7280]">Response Time</th>
                          <th className="text-left py-3 px-4 text-sm font-medium text-[#6B7280]">Last Check</th>
                        </tr>
                      </thead>
                      <tbody>
                        {health.map((service, index) => (
                          <tr key={index} className="border-b border-gray-100 hover:bg-gray-50">
                            <td className="py-4 px-4">
                              <div className="flex items-center gap-2">
                                {getStatusIcon(service.status)}
                                <span className="font-medium text-[#1F2937]">{service.name}</span>
                              </div>
                            </td>
                            <td className="py-4 px-4">
                              {getStatusBadge(service.status)}
                            </td>
                            <td className="py-4 px-4 text-[#6B7280]">
                              {service.responseTime}ms
                            </td>
                            <td className="py-4 px-4 text-[#6B7280]">
                              {formatTimestamp(service.lastCheck)}
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              </Card>
            </div>

            {/* Recent Activity */}
            <div className="lg:col-span-1">
              <Card>
                <div className="p-6">
                  <h2 className="text-xl font-bold text-[#1F2937] mb-6">Recent Activity</h2>
                  <div className="space-y-4">
                    {activity.map((item) => (
                      <div key={item.id} className="flex gap-3">
                        <div className="text-2xl">{getActivityIcon(item.type)}</div>
                        <div className="flex-1">
                          <p className="text-sm text-[#1F2937]">{item.message}</p>
                          <p className="text-xs text-[#6B7280] mt-1">
                            {formatTimestamp(item.timestamp)}
                          </p>
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              </Card>
            </div>
          </div>

          {/* User Statistics */}
          {stats?.usersByRole && (
            <div className="mt-6">
              <Card>
                <div className="p-6">
                  <h2 className="text-xl font-bold text-[#1F2937] mb-6">Users by Role</h2>
                  <div className="grid grid-cols-2 md:grid-cols-4 gap-6">
                    {Object.entries(stats.usersByRole).map(([role, count]) => (
                      <div key={role} className="text-center">
                        <p className="text-3xl font-bold text-[#FF6B35] mb-2">{count}</p>
                        <p className="text-sm text-[#6B7280] capitalize">{role.toLowerCase()}s</p>
                      </div>
                    ))}
                  </div>
                </div>
              </Card>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}