import { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router';
import { ArrowLeft, CheckCircle2, Clock, Package, Truck, Home, Phone, User } from 'lucide-react';
import { Card } from '../components/Card';
import { Button } from '../components/Button';
import { Badge } from '../components/Badge';
import trackingService from '../services/trackingService';
import { toast } from 'sonner';

export function OrderTracking() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [tracking, setTracking] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadTracking();

    // Auto-refresh every 30 seconds for real-time updates
    const interval = setInterval(() => {
      loadTracking();
    }, 30000);

    return () => clearInterval(interval);
  }, [id]);

  const loadTracking = async () => {
    try {
      const data = await trackingService.getOrderTracking(id);
      setTracking(data);
      setLoading(false);
    } catch (error) {
      console.error('Error loading tracking:', error);
      setTracking(null);
      setLoading(false);
      // Only show toast on first load, not on interval refreshes
      if (loading) {
        toast.error(error.message || 'Failed to load tracking information');
      }
    }
  };

  const statusSteps = [
    {
      key: 'Order Placed',
      icon: CheckCircle2,
      label: 'Order Placed',
      description: 'We have received your order'
    },
    {
      key: 'Restaurant Confirmed',
      icon: Clock,
      label: 'Restaurant Confirmed',
      description: 'Restaurant is preparing your food'
    },
    {
      key: 'Preparing Food',
      icon: Package,
      label: 'Preparing Food',
      description: 'Your delicious meal is being prepared'
    },
    {
      key: 'Out for Delivery',
      icon: Truck,
      label: 'Out for Delivery',
      description: 'Your order is on the way'
    },
    {
      key: 'Delivered',
      icon: Home,
      label: 'Delivered',
      description: 'Enjoy your meal!'
    }
  ];

  if (loading) {
    return (
      <div className="min-h-screen bg-[#F9FAFB] flex items-center justify-center">
        <div className="text-center">
          <div className="animate-spin rounded-full h-16 w-16 border-b-2 border-[#FF6B35] mx-auto mb-4"></div>
          <p className="text-[#6B7280]">Loading tracking information...</p>
        </div>
      </div>
    );
  }

  if (!tracking) {
    return (
      <div className="min-h-screen bg-[#F9FAFB] flex items-center justify-center">
        <div className="text-center">
          <p className="text-[#6B7280] mb-4">Order not found</p>
          <Button onClick={() => navigate('/orders/history')}>View Order History</Button>
        </div>
      </div>
    );
  }

  const currentStepIndex = statusSteps.findIndex(step =>
    tracking.timeline.includes(step.key)
  );

  return (
    <div className="min-h-screen bg-[#F9FAFB]">
      {/* Header */}
      <div className="bg-white shadow-md sticky top-0 z-50">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between items-center h-16">
            <button
              onClick={() => navigate('/orders/history')}
              className="flex items-center gap-2 text-[#1F2937] hover:text-[#FF6B35] transition-colors"
            >
              <ArrowLeft size={20} />
              Back to Orders
            </button>

            <h1 className="text-2xl font-bold text-[#FF6B35]">Order #{id}</h1>

            <div className="w-32"></div>
          </div>
        </div>
      </div>

      <div className="max-w-5xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Status Banner */}
        <Card className="mb-8 bg-gradient-to-r from-[#FF6B35] to-[#ff8a5c] text-white">
          <div className="p-8 text-center">
            <h2 className="text-3xl font-bold mb-2">
              {statusSteps[currentStepIndex]?.label || 'Processing'}
            </h2>
            <p className="text-lg opacity-90 mb-4">
              {statusSteps[currentStepIndex]?.description || 'Your order is being processed'}
            </p>
            {tracking.status !== 'DELIVERED' && (
              <p className="text-sm opacity-75">
                Estimated delivery: {tracking.estimatedDeliveryTime}
              </p>
            )}
          </div>
        </Card>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          {/* Timeline */}
          <div className="lg:col-span-2">
            <Card>
              <div className="p-6">
                <h3 className="text-xl font-bold text-[#1F2937] mb-6">Order Status</h3>

                <div className="space-y-6">
                  {statusSteps.map((step, index) => {
                    const isCompleted = tracking.timeline.includes(step.key);
                    const isCurrent = index === currentStepIndex;
                    const Icon = step.icon;

                    return (
                      <div key={step.key} className="flex gap-4">
                        <div className="flex flex-col items-center">
                          <div className={`w-12 h-12 rounded-full flex items-center justify-center transition-all ${isCompleted
                              ? 'bg-[#10B981] text-white'
                              : isCurrent
                                ? 'bg-[#FF6B35] text-white animate-pulse'
                                : 'bg-gray-200 text-gray-400'
                            }`}>
                            <Icon size={24} />
                          </div>
                          {index < statusSteps.length - 1 && (
                            <div className={`w-0.5 h-12 mt-2 transition-all ${isCompleted ? 'bg-[#10B981]' : 'bg-gray-200'
                              }`} />
                          )}
                        </div>

                        <div className="flex-1 pb-8">
                          <h4 className={`font-medium mb-1 ${isCompleted || isCurrent ? 'text-[#1F2937]' : 'text-gray-400'
                            }`}>
                            {step.label}
                          </h4>
                          <p className={`text-sm ${isCompleted || isCurrent ? 'text-[#6B7280]' : 'text-gray-400'
                            }`}>
                            {step.description}
                          </p>
                          {isCompleted && (
                            <Badge variant="success" className="mt-2">Completed</Badge>
                          )}
                          {isCurrent && !isCompleted && (
                            <Badge variant="warning" className="mt-2">In Progress</Badge>
                          )}
                        </div>
                      </div>
                    );
                  })}
                </div>
              </div>
            </Card>

            {/* Map Placeholder */}
            {tracking.status === 'OUT_FOR_DELIVERY' && (
              <Card className="mt-6">
                <div className="p-6">
                  <h3 className="text-xl font-bold text-[#1F2937] mb-4">Live Tracking</h3>
                  <div className="bg-gray-100 rounded-lg h-64 flex items-center justify-center">
                    <div className="text-center text-[#6B7280]">
                      <Truck size={48} className="mx-auto mb-2" />
                      <p>Map integration would appear here</p>
                      <p className="text-sm">Showing delivery agent location in real-time</p>
                    </div>
                  </div>
                </div>
              </Card>
            )}
          </div>

          {/* Delivery Info */}
          <div className="lg:col-span-1 space-y-6">
            {/* Delivery Agent */}
            {tracking.agentName && tracking.agentName !== 'Not assigned yet' && (
              <Card>
                <div className="p-6">
                  <h3 className="font-bold text-[#1F2937] mb-4">Delivery Agent</h3>
                  <div className="flex items-center gap-3 mb-4">
                    <div className="w-12 h-12 bg-[#FF6B35] rounded-full flex items-center justify-center text-white font-bold">
                      {tracking.agentName.charAt(0)}
                    </div>
                    <div>
                      <p className="font-medium text-[#1F2937]">{tracking.agentName}</p>
                      <div className="flex items-center gap-1 text-sm text-[#6B7280]">
                        <User size={14} />
                        <span>Delivery Partner</span>
                      </div>
                    </div>
                  </div>
                  {tracking.agentPhone && (
                    <a
                      href={`tel:${tracking.agentPhone}`}
                      className="flex items-center justify-center gap-2 w-full py-2 bg-[#10B981] text-white rounded-lg hover:bg-[#059669] transition-colors"
                    >
                      <Phone size={18} />
                      <span>Call Agent</span>
                    </a>
                  )}
                </div>
              </Card>
            )}

            {/* Help & Support */}
            <Card>
              <div className="p-6">
                <h3 className="font-bold text-[#1F2937] mb-4">Need Help?</h3>
                <div className="space-y-3">
                  <Button variant="outline" className="w-full justify-center">
                    Contact Support
                  </Button>
                  <Button variant="outline" className="w-full justify-center">
                    Report Issue
                  </Button>
                </div>
              </div>
            </Card>

            {/* Quick Actions */}
            {tracking.status === 'DELIVERED' && (
              <Card>
                <div className="p-6">
                  <h3 className="font-bold text-[#1F2937] mb-4">Order Complete</h3>
                  <div className="space-y-3">
                    <Link to="/restaurants">
                      <Button className="w-full justify-center">
                        Order Again
                      </Button>
                    </Link>
                    <Button variant="outline" className="w-full justify-center">
                      Rate Order
                    </Button>
                  </div>
                </div>
              </Card>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}