import { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router';
import { ArrowLeft, Clock, MapPin, ShoppingBag, Eye, RotateCcw } from 'lucide-react';
import { Card } from '../components/Card';
import { Button } from '../components/Button';
import { Badge } from '../components/Badge';
import { LoadingSkeleton } from '../components/LoadingSkeleton';
import orderService from '../services/orderService';
import { sessionAPI } from '../utils/api';

export function OrderHistory() {
  const navigate = useNavigate();
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [user] = useState(sessionAPI.getCurrentUser());

  useEffect(() => {
    loadOrders();
  }, []);

  const loadOrders = async () => {
    if (!user) {
      navigate('/login');
      return;
    }

    setLoading(true);
    try {
      const customerId = user.userId || user.id;
      const data = await orderService.getByCustomer(customerId);
      // Sort by date, newest first
      data.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt));
      setOrders(data);
    } catch (error) {
      console.error('Error loading orders:', error);
    } finally {
      setLoading(false);
    }
  };

  const getStatusBadge = (status) => {
    const statusConfig = {
      'PENDING': { variant: 'warning', label: 'Pending' },
      'CONFIRMED': { variant: 'primary', label: 'Confirmed' },
      'PREPARING': { variant: 'primary', label: 'Preparing' },
      'OUT_FOR_DELIVERY': { variant: 'primary', label: 'Out for Delivery' },
      'DELIVERED': { variant: 'success', label: 'Delivered' },
      'CANCELLED': { variant: 'error', label: 'Cancelled' }
    };

    const config = statusConfig[status] || { variant: 'default', label: status };
    return <Badge variant={config.variant}>{config.label}</Badge>;
  };

  const formatDate = (dateString) => {
    const date = new Date(dateString);
    const now = new Date();
    const diff = now - date;
    const days = Math.floor(diff / (1000 * 60 * 60 * 24));

    if (days === 0) {
      return 'Today';
    } else if (days === 1) {
      return 'Yesterday';
    } else if (days < 7) {
      return `${days} days ago`;
    } else {
      return date.toLocaleDateString('en-US', {
        month: 'short',
        day: 'numeric',
        year: 'numeric'
      });
    }
  };

  return (
    <div className="min-h-screen bg-[#F9FAFB]">
      {/* Header */}
      <div className="bg-white shadow-md sticky top-0 z-50">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between items-center h-16">
            <button
              onClick={() => navigate('/restaurants')}
              className="flex items-center gap-2 text-[#1F2937] hover:text-[#FF6B35] transition-colors"
            >
              <ArrowLeft size={20} />
              Back
            </button>

            <h1 className="text-2xl font-bold text-[#FF6B35]">My Orders</h1>

            <div className="w-20"></div>
          </div>
        </div>
      </div>

      <div className="max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {loading ? (
          <div className="space-y-4">
            {[...Array(3)].map((_, i) => (
              <LoadingSkeleton key={i} type="card" />
            ))}
          </div>
        ) : orders.length === 0 ? (
          <Card>
            <div className="p-12 text-center">
              <ShoppingBag size={64} className="mx-auto mb-4 text-gray-300" />
              <h2 className="text-2xl font-bold text-[#1F2937] mb-2">No orders yet</h2>
              <p className="text-[#6B7280] mb-6">
                Start exploring restaurants and place your first order!
              </p>
              <Link to="/restaurants">
                <Button>Browse Restaurants</Button>
              </Link>
            </div>
          </Card>
        ) : (
          <div className="space-y-4">
            {orders.map((order) => (
              <Card key={order.id} hover>
                <div className="p-6">
                  <div className="flex flex-col md:flex-row md:items-start md:justify-between gap-4 mb-4">
                    <div className="flex-1">
                      <div className="flex items-center gap-3 mb-2">
                        <h3 className="text-xl font-bold text-[#1F2937]">
                          {order.restaurantName}
                        </h3>
                        {getStatusBadge(order.status)}
                      </div>

                      <div className="space-y-1 text-sm text-[#6B7280]">
                        <div className="flex items-center gap-2">
                          <Clock size={16} />
                          <span>{formatDate(order.createdAt)}</span>
                        </div>
                        <div className="flex items-center gap-2">
                          <MapPin size={16} />
                          <span className="line-clamp-1">{order.deliveryAddress}</span>
                        </div>
                      </div>
                    </div>

                    <div className="text-right">
                      <p className="text-sm text-[#6B7280] mb-1">Order #{order.id}</p>
                      <p className="text-2xl font-bold text-[#FF6B35]">
                        ${order.totalAmount.toFixed(2)}
                      </p>
                    </div>
                  </div>

                  {/* Order Items */}
                  <div className="mb-4 pb-4 border-b border-gray-200">
                    <p className="text-sm text-[#6B7280] mb-2">
                      {order.items.length} item{order.items.length > 1 ? 's' : ''}
                    </p>
                    <div className="flex flex-wrap gap-2">
                      {order.items.map((item, idx) => (
                        <span
                          key={idx}
                          className="inline-flex items-center px-2 py-1 bg-gray-100 rounded text-sm"
                        >
                          {item.quantity}x {item.name}
                        </span>
                      ))}
                    </div>
                  </div>

                  {/* Actions */}
                  <div className="flex flex-col sm:flex-row gap-3">
                    <Link to={`/orders/${order.id}/track`} className="flex-1">
                      <Button variant="primary" className="w-full justify-center gap-2">
                        <Eye size={18} />
                        Track Order
                      </Button>
                    </Link>

                    {order.status === 'DELIVERED' && (
                      <Button
                        variant="outline"
                        className="flex-1 justify-center gap-2"
                        onClick={() => navigate('/restaurants')}
                      >
                        <RotateCcw size={18} />
                        Reorder
                      </Button>
                    )}

                    {order.status === 'DELIVERED' && (
                      <Button
                        variant="outline"
                        className="flex-1 justify-center"
                      >
                        Rate Order
                      </Button>
                    )}
                  </div>
                </div>
              </Card>
            ))}
          </div>
        )}
      </div>

      <style>{`
        .line-clamp-1 {
          display: -webkit-box;
          -webkit-line-clamp: 1;
          -webkit-box-orient: vertical;
          overflow: hidden;
        }
      `}</style>
    </div>
  );
}
