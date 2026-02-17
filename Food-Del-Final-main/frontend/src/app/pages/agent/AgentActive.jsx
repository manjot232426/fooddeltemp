import { useState, useEffect } from 'react';
import { useNavigate, useSearchParams } from 'react-router';
import { MapPin, Phone, Navigation, Package, CheckCircle, Clock } from 'lucide-react';
import { Card } from '../../components/Card';
import { Button } from '../../components/Button';
import { Badge } from '../../components/Badge';
import agentService from '../../services/agentService';

export function AgentActive() {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const [deliveryStatus, setDeliveryStatus] = useState('ASSIGNED'); // ASSIGNED, PICKUP, IN_TRANSIT, DELIVERED
  const [delivery, setDelivery] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadActiveDelivery();
  }, []);

  const loadActiveDelivery = async () => {
    try {
      const user = JSON.parse(localStorage.getItem('currentUser') || 'null');
      if (!user || user.role !== 'AGENT') {
        navigate('/login');
        return;
      }

      const agentId = user.userId;
      const deliveryId = searchParams.get('id');

      // Load active deliveries
      const activeDeliveries = await agentService.getActiveDeliveries(agentId);

      let activeDelivery;
      if (deliveryId) {
        activeDelivery = activeDeliveries.find(d => d.id === parseInt(deliveryId));
      } else {
        activeDelivery = activeDeliveries[0];
      }

      if (!activeDelivery) {
        navigate('/agent/queue');
        return;
      }

      setDelivery({
        id: activeDelivery.id,
        orderId: activeDelivery.orderId,
        restaurant: {
          name: "Restaurant", // TODO: Get from order service
          address: activeDelivery.pickupAddress,
          phone: activeDelivery.restaurantPhone || "+1234567890"
        },
        customer: {
          name: "Customer", // TODO: Get from order service
          address: activeDelivery.deliveryAddress,
          phone: activeDelivery.customerPhone || "+1234567891"
        },
        items: [], // TODO: Get from order service
        deliveryFee: activeDelivery.deliveryCost,
        distance: activeDelivery.distanceKm,
        estimatedTime: 15 // TODO: Calculate from distance
      });

      // Map backend status to frontend status
      const statusMap = {
        'ASSIGNED': 'ASSIGNED',
        'PICKED_UP': 'IN_TRANSIT',
        'DELIVERED': 'DELIVERED'
      };
      setDeliveryStatus(statusMap[activeDelivery.status] || 'ASSIGNED');

    } catch (error) {
      console.error('Error loading active delivery:', error);
      navigate('/agent/queue');
    } finally {
      setLoading(false);
    }
  };

  const statusSteps = [
    { key: 'ASSIGNED', label: 'Assigned', icon: Package },
    { key: 'PICKUP', label: 'Pickup', icon: MapPin },
    { key: 'IN_TRANSIT', label: 'In Transit', icon: Navigation },
    { key: 'DELIVERED', label: 'Delivered', icon: CheckCircle }
  ];

  const getCurrentStepIndex = () => {
    return statusSteps.findIndex(step => step.key === deliveryStatus);
  };

  const handleStatusUpdate = async () => {
    try {
      const user = JSON.parse(localStorage.getItem('currentUser') || 'null');
      if (!user || !delivery) return;

      const currentIndex = getCurrentStepIndex();

      if (currentIndex === 0) {
        // Arrived at restaurant
        await agentService.arriveAtPickup(user.userId, delivery.id);
        setDeliveryStatus('PICKUP');
      } else if (currentIndex === 1) {
        // Picked up order
        await agentService.pickupOrder(user.userId, delivery.id);
        setDeliveryStatus('IN_TRANSIT');
      } else if (currentIndex === 2) {
        // Complete delivery
        await agentService.completeDelivery(user.userId, delivery.id, '');
        setDeliveryStatus('DELIVERED');
        alert('Delivery completed! Great job!');
        navigate('/agent/queue');
      }
    } catch (error) {
      console.error('Error updating delivery status:', error);
      alert('Failed to update delivery status. Please try again.');
    }
  };

  const getActionButtonText = () => {
    switch (deliveryStatus) {
      case 'ASSIGNED':
        return 'Arrived at Restaurant';
      case 'PICKUP':
        return 'Picked Up Order';
      case 'IN_TRANSIT':
        return 'Complete Delivery';
      case 'DELIVERED':
        return 'Finish';
      default:
        return 'Next Step';
    }
  };

  const openNavigation = (address) => {
    const encodedAddress = encodeURIComponent(address);
    window.open(`https://www.google.com/maps/search/?api=1&query=${encodedAddress}`, '_blank');
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-[#F9FAFB] flex items-center justify-center">
        <div className="text-center">
          <div className="w-16 h-16 border-4 border-[#FF6B35] border-t-transparent rounded-full animate-spin mx-auto mb-4"></div>
          <p className="text-[#6B7280]">Loading delivery...</p>
        </div>
      </div>
    );
  }

  if (!delivery) {
    return (
      <div className="min-h-screen bg-[#F9FAFB] flex items-center justify-center">
        <div className="text-center">
          <p className="text-[#6B7280]">No active delivery found</p>
          <Button onClick={() => navigate('/agent/queue')} className="mt-4">
            Go to Queue
          </Button>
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
              <h1 className="text-2xl sm:text-3xl font-bold">Active Delivery</h1>
              <p className="text-[#E0E7FF] mt-1">Delivery #{delivery.id}</p>
            </div>
            <nav className="hidden md:flex gap-4">
              <a href="/agent/queue" className="px-4 py-2 hover:bg-white/10 rounded-lg transition">
                Queue
              </a>
              <a href="/agent/active" className="px-4 py-2 bg-white/10 rounded-lg hover:bg-white/20 transition">
                Active
              </a>
              <a href="/agent/history" className="px-4 py-2 hover:bg-white/10 rounded-lg transition">
                History
              </a>
            </nav>
          </div>
        </div>
      </header>

      <main className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Status Stepper */}
        <Card className="p-6 mb-6">
          <h2 className="text-lg font-bold text-[#1F2937] mb-6">Delivery Status</h2>
          <div className="flex justify-between items-center">
            {statusSteps.map((step, index) => {
              const Icon = step.icon;
              const currentIndex = getCurrentStepIndex();
              const isCompleted = index < currentIndex;
              const isCurrent = index === currentIndex;

              return (
                <div key={step.key} className="flex-1 flex flex-col items-center relative">
                  {/* Line to next step */}
                  {index < statusSteps.length - 1 && (
                    <div className="absolute top-6 left-1/2 w-full h-0.5 -z-10">
                      <div
                        className={`h-full transition-colors ${isCompleted ? 'bg-[#10B981]' : 'bg-[#E5E7EB]'
                          }`}
                      />
                    </div>
                  )}

                  {/* Step circle */}
                  <div
                    className={`w-12 h-12 rounded-full flex items-center justify-center mb-2 transition-colors ${isCompleted
                      ? 'bg-[#10B981] text-white'
                      : isCurrent
                        ? 'bg-[#FF6B35] text-white'
                        : 'bg-[#E5E7EB] text-[#6B7280]'
                      }`}
                  >
                    <Icon className="w-6 h-6" />
                  </div>

                  {/* Step label */}
                  <p
                    className={`text-sm font-medium text-center ${isCompleted || isCurrent ? 'text-[#1F2937]' : 'text-[#6B7280]'
                      }`}
                  >
                    {step.label}
                  </p>
                </div>
              );
            })}
          </div>
        </Card>

        {/* Map Placeholder */}
        <Card className="mb-6 overflow-hidden">
          <div className="bg-gradient-to-br from-[#DBEAFE] to-[#E0E7FF] h-64 flex items-center justify-center">
            <div className="text-center">
              <MapPin className="w-16 h-16 text-[#004E89] mx-auto mb-4" />
              <p className="text-[#004E89] font-medium">Map View</p>
              <p className="text-sm text-[#6B7280]">
                {delivery.distance} km • ~{delivery.estimatedTime} mins
              </p>
            </div>
          </div>
        </Card>

        {/* Pickup Details */}
        <Card className="p-6 mb-6">
          <div className="flex items-start justify-between mb-4">
            <div className="flex items-start">
              <div className="bg-[#FF6B35] p-3 rounded-lg mr-4">
                <MapPin className="w-6 h-6 text-white" />
              </div>
              <div>
                <p className="text-sm font-medium text-[#6B7280] mb-1">Pickup Location</p>
                <h3 className="text-lg font-bold text-[#1F2937]">{delivery.restaurant.name}</h3>
                <p className="text-[#6B7280] mt-1">{delivery.restaurant.address}</p>
                <div className="flex items-center mt-2 text-[#6B7280]">
                  <Phone className="w-4 h-4 mr-2" />
                  <a href={`tel:${delivery.restaurant.phone}`} className="hover:text-[#FF6B35]">
                    {delivery.restaurant.phone}
                  </a>
                </div>
              </div>
            </div>
            {deliveryStatus === 'ASSIGNED' && (
              <Badge variant="warning">Go here first</Badge>
            )}
          </div>
          <Button
            onClick={() => openNavigation(delivery.restaurant.address)}
            variant="outline"
            className="w-full border-[#FF6B35] text-[#FF6B35] hover:bg-[#FF6B35] hover:text-white"
          >
            <Navigation className="w-4 h-4 mr-2" />
            Navigate to Restaurant
          </Button>
        </Card>

        {/* Delivery Details */}
        <Card className="p-6 mb-6">
          <div className="flex items-start justify-between mb-4">
            <div className="flex items-start">
              <div className="bg-[#10B981] p-3 rounded-lg mr-4">
                <MapPin className="w-6 h-6 text-white" />
              </div>
              <div>
                <p className="text-sm font-medium text-[#6B7280] mb-1">Delivery Location</p>
                <h3 className="text-lg font-bold text-[#1F2937]">{delivery.customer.name}</h3>
                <p className="text-[#6B7280] mt-1">{delivery.customer.address}</p>
                <div className="flex items-center mt-2 text-[#6B7280]">
                  <Phone className="w-4 h-4 mr-2" />
                  <a href={`tel:${delivery.customer.phone}`} className="hover:text-[#10B981]">
                    {delivery.customer.phone}
                  </a>
                </div>
              </div>
            </div>
            {deliveryStatus === 'IN_TRANSIT' && (
              <Badge variant="success">Current destination</Badge>
            )}
          </div>
          <Button
            onClick={() => openNavigation(delivery.customer.address)}
            variant="outline"
            className="w-full border-[#10B981] text-[#10B981] hover:bg-[#10B981] hover:text-white"
            disabled={deliveryStatus === 'ASSIGNED'}
          >
            <Navigation className="w-4 h-4 mr-2" />
            Navigate to Customer
          </Button>
        </Card>

        {/* Order Items */}
        <Card className="p-6 mb-6">
          <h3 className="text-lg font-bold text-[#1F2937] mb-4 flex items-center">
            <Package className="w-5 h-5 mr-2" />
            Order Items ({delivery.items.length})
          </h3>
          <div className="space-y-3">
            {delivery.items.map((item, index) => (
              <div key={index} className="flex justify-between items-center p-3 bg-[#F9FAFB] rounded-lg">
                <div>
                  <p className="font-medium text-[#1F2937]">{item.name}</p>
                  <p className="text-sm text-[#6B7280]">Quantity: {item.quantity}</p>
                </div>
                <p className="font-medium text-[#1F2937]">
                  ${(item.price * item.quantity).toFixed(2)}
                </p>
              </div>
            ))}
          </div>
          <div className="mt-4 pt-4 border-t border-[#E5E7EB] flex justify-between items-center">
            <p className="font-medium text-[#6B7280]">Your Delivery Fee</p>
            <p className="text-xl font-bold text-[#10B981]">
              ${delivery.deliveryFee.toFixed(2)}
            </p>
          </div>
        </Card>

        {/* Action Button */}
        <Button
          onClick={handleStatusUpdate}
          className="w-full bg-[#FF6B35] hover:bg-[#FF5722] text-white text-lg py-4 mb-4"
        >
          {deliveryStatus === 'DELIVERED' ? (
            <CheckCircle className="w-5 h-5 mr-2" />
          ) : (
            <Clock className="w-5 h-5 mr-2" />
          )}
          {getActionButtonText()}
        </Button>

        {/* Help Text */}
        <Card className="p-4 bg-[#EFF6FF]">
          <p className="text-sm text-[#1E40AF] text-center">
            {deliveryStatus === 'ASSIGNED' && 'Head to the restaurant to pick up the order'}
            {deliveryStatus === 'PICKUP' && 'Collect the order from the restaurant'}
            {deliveryStatus === 'IN_TRANSIT' && 'Deliver the order to the customer'}
            {deliveryStatus === 'DELIVERED' && 'Delivery completed successfully!'}
          </p>
        </Card>
      </main>
    </div>
  );
}