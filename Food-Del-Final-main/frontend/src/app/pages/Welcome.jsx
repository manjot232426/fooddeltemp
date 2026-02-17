import { Link } from 'react-router';
import { UtensilsCrossed, Users, Store, Truck, Shield, ArrowRight } from 'lucide-react';
import { Button } from '../components/Button';
import { Card } from '../components/Card';

export function Welcome() {
  const features = [
    {
      icon: Users,
      title: 'Customer Experience',
      description: 'Browse restaurants, order food, and track deliveries in real-time',
      link: '/login',
      color: '#FF6B35'
    },
    {
      icon: Store,
      title: 'Restaurant Owner',
      description: 'Manage your restaurant, menu, and incoming orders',
      link: '/login',
      color: '#004E89'
    },
    {
      icon: Truck,
      title: 'Delivery Agent',
      description: 'Accept deliveries and earn money on your schedule',
      link: '/login',
      color: '#10B981'
    },
    {
      icon: Shield,
      title: 'Admin Panel',
      description: 'Monitor platform, manage users, and handle disputes',
      link: '/login',
      color: '#F59E0B'
    }
  ];

  return (
    <div className="min-h-screen bg-gradient-to-br from-[#FF6B35] via-[#ff8a5c] to-[#004E89]">
      <div className="min-h-screen bg-black/10 backdrop-blur-sm">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
          {/* Header */}
          <div className="text-center mb-16">
            <UtensilsCrossed className="w-20 h-20 mx-auto mb-6 text-white" />
            <h1 className="text-5xl md:text-6xl font-bold text-white mb-4">
              FoodExpress
            </h1>
            <p className="text-xl md:text-2xl text-white/90 mb-8">
              Modern Food Delivery Platform
            </p>
            <div className="flex gap-4 justify-center">
              <Link to="/login">
                <Button size="lg" variant="secondary" className="gap-2">
                  Sign In
                  <ArrowRight size={20} />
                </Button>
              </Link>
              <Link to="/register">
                <Button size="lg" className="gap-2 bg-white text-[#FF6B35] hover:bg-gray-100">
                  Get Started
                  <ArrowRight size={20} />
                </Button>
              </Link>
            </div>
          </div>

          {/* Features Grid */}
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-16">
            {features.map((feature, index) => {
              const Icon = feature.icon;
              return (
                <Card key={index} hover className="bg-white/95 backdrop-blur">
                  <div className="p-6 text-center">
                    <div 
                      className="w-16 h-16 rounded-full flex items-center justify-center mx-auto mb-4"
                      style={{ backgroundColor: feature.color + '20' }}
                    >
                      <Icon size={32} style={{ color: feature.color }} />
                    </div>
                    <h3 className="text-lg font-bold text-[#1F2937] mb-2">
                      {feature.title}
                    </h3>
                    <p className="text-sm text-[#6B7280] mb-4">
                      {feature.description}
                    </p>
                    <Link to={feature.link}>
                      <Button variant="outline" size="sm" className="w-full">
                        Learn More
                      </Button>
                    </Link>
                  </div>
                </Card>
              );
            })}
          </div>

          {/* Demo Credentials */}
          <Card className="bg-white/95 backdrop-blur max-w-4xl mx-auto">
            <div className="p-8">
              <h2 className="text-2xl font-bold text-[#1F2937] text-center mb-6">
                Demo Credentials
              </h2>
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
                <div className="p-4 bg-[#F9FAFB] rounded-lg">
                  <div className="font-bold text-[#FF6B35] mb-2">Customer</div>
                  <div className="text-sm text-[#6B7280]">
                    <div>customer@test.com</div>
                    <div className="text-xs mt-1">Password: password</div>
                  </div>
                </div>
                <div className="p-4 bg-[#F9FAFB] rounded-lg">
                  <div className="font-bold text-[#004E89] mb-2">Restaurant Owner</div>
                  <div className="text-sm text-[#6B7280]">
                    <div>owner@test.com</div>
                    <div className="text-xs mt-1">Password: password</div>
                  </div>
                </div>
                <div className="p-4 bg-[#F9FAFB] rounded-lg">
                  <div className="font-bold text-[#10B981] mb-2">Delivery Agent</div>
                  <div className="text-sm text-[#6B7280]">
                    <div>agent@test.com</div>
                    <div className="text-xs mt-1">Password: password</div>
                  </div>
                </div>
                <div className="p-4 bg-[#F9FAFB] rounded-lg">
                  <div className="font-bold text-[#F59E0B] mb-2">Admin</div>
                  <div className="text-sm text-[#6B7280]">
                    <div>admin@test.com</div>
                    <div className="text-xs mt-1">Password: password</div>
                  </div>
                </div>
              </div>
            </div>
          </Card>

          {/* Features List */}
          <div className="mt-16 max-w-4xl mx-auto">
            <Card className="bg-white/95 backdrop-blur">
              <div className="p-8">
                <h2 className="text-2xl font-bold text-[#1F2937] text-center mb-8">
                  Platform Features
                </h2>
                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                  <div>
                    <h3 className="font-bold text-[#FF6B35] mb-3">Customer Features</h3>
                    <ul className="space-y-2 text-sm text-[#6B7280]">
                      <li>✓ Browse restaurants with filters</li>
                      <li>✓ Search by cuisine or restaurant</li>
                      <li>✓ View menu items and prices</li>
                      <li>✓ Add items to cart</li>
                      <li>✓ Secure checkout process</li>
                      <li>✓ Real-time order tracking</li>
                      <li>✓ Order history</li>
                    </ul>
                  </div>
                  <div>
                    <h3 className="font-bold text-[#004E89] mb-3">Design System</h3>
                    <ul className="space-y-2 text-sm text-[#6B7280]">
                      <li>✓ Modern, clean interface</li>
                      <li>✓ Responsive design</li>
                      <li>✓ Inter font family</li>
                      <li>✓ Custom color palette</li>
                      <li>✓ Loading skeletons</li>
                      <li>✓ Toast notifications</li>
                      <li>✓ Smooth animations</li>
                    </ul>
                  </div>
                  <div>
                    <h3 className="font-bold text-[#10B981] mb-3">Technical Stack</h3>
                    <ul className="space-y-2 text-sm text-[#6B7280]">
                      <li>✓ React 18.3 with JSX</li>
                      <li>✓ Vite build tool</li>
                      <li>✓ React Router v7</li>
                      <li>✓ Tailwind CSS v4</li>
                      <li>✓ Lucide React icons</li>
                      <li>✓ Sonner toasts</li>
                      <li>✓ Mock API with localStorage</li>
                    </ul>
                  </div>
                  <div>
                    <h3 className="font-bold text-[#F59E0B] mb-3">Coming Soon</h3>
                    <ul className="space-y-2 text-sm text-[#6B7280]">
                      <li>→ Restaurant owner dashboard</li>
                      <li>→ Delivery agent interface</li>
                      <li>→ Admin panel</li>
                      <li>→ Real-time notifications</li>
                      <li>→ Payment integration</li>
                      <li>→ Rating & reviews</li>
                      <li>→ Live map tracking</li>
                    </ul>
                  </div>
                </div>
              </div>
            </Card>
          </div>
        </div>
      </div>
    </div>
  );
}
