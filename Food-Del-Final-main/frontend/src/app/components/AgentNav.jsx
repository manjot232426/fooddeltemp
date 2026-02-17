import { Link, useLocation, useNavigate } from 'react-router';
import { LayoutDashboard, List, Package, History, DollarSign, LogOut, Power } from 'lucide-react';
import { sessionAPI } from '../utils/api';
import { toast } from 'sonner';
import { useState } from 'react';

export function AgentNav() {
  const location = useLocation();
  const navigate = useNavigate();
  const user = sessionAPI.getCurrentUser();
  const [isAvailable, setIsAvailable] = useState(true);

  const handleLogout = () => {
    sessionAPI.clearSession();
    toast.success('Logged out successfully');
    navigate('/login');
  };

  const toggleAvailability = () => {
    setIsAvailable(!isAvailable);
    toast.success(`Status changed to ${!isAvailable ? 'Available' : 'Offline'}`);
  };

  const navLinks = [
    { to: '/agent/dashboard', icon: LayoutDashboard, label: 'Dashboard' },
    { to: '/agent/queue', icon: List, label: 'Queue' },
    { to: '/agent/active', icon: Package, label: 'Active' },
    { to: '/agent/history', icon: History, label: 'History' },
    { to: '/agent/earnings', icon: DollarSign, label: 'Earnings' }
  ];

  const isActive = (path) => location.pathname === path;

  return (
    <nav className="bg-white shadow-md sticky top-0 z-50">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex justify-between items-center h-16">
          {/* Logo */}
          <Link to="/agent/dashboard" className="flex items-center gap-2">
            <div className="w-10 h-10 bg-[#FF6B35] rounded-lg flex items-center justify-center">
              <span className="text-white font-bold text-xl">FE</span>
            </div>
            <div>
              <span className="text-xl font-bold text-[#004E89]">FoodExpress</span>
              <span className="block text-xs text-[#6B7280]">Delivery Agent</span>
            </div>
          </Link>

          {/* Nav Links */}
          <div className="hidden md:flex items-center gap-1">
            {navLinks.map((link) => {
              const Icon = link.icon;
              const active = isActive(link.to);

              return (
                <Link
                  key={link.to}
                  to={link.to}
                  className={`flex items-center gap-2 px-4 py-2 rounded-lg transition-colors ${active
                    ? 'bg-[#FF6B35] text-white'
                    : 'text-[#6B7280] hover:bg-gray-100 hover:text-[#1F2937]'
                    }`}
                >
                  <Icon size={18} />
                  <span className="font-medium">{link.label}</span>
                </Link>
              );
            })}
          </div>

          {/* Status and User Profile */}
          <div className="flex items-center gap-3">
            {/* Availability Toggle */}
            <button
              onClick={toggleAvailability}
              className={`flex items-center gap-2 px-4 py-2 rounded-lg font-medium transition-colors ${isAvailable
                ? 'bg-green-100 text-green-700 hover:bg-green-200'
                : 'bg-gray-100 text-gray-700 hover:bg-gray-200'
                }`}
            >
              <Power size={16} />
              <span className="hidden sm:inline">{isAvailable ? 'Available' : 'Offline'}</span>
            </button>

            <div className="hidden sm:block text-right">
              <p className="text-sm font-medium text-[#1F2937]">{user?.name}</p>
              <p className="text-xs text-[#6B7280]">Delivery Agent</p>
            </div>
            <div className="w-10 h-10 bg-[#FF6B35] rounded-full flex items-center justify-center text-white font-bold">
              {user?.name?.charAt(0) || 'A'}
            </div>
            <button
              onClick={handleLogout}
              className="p-2 text-[#6B7280] hover:text-red-600 hover:bg-red-50 rounded-lg transition-colors"
              title="Logout"
            >
              <LogOut size={20} />
            </button>
          </div>
        </div>
      </div>

      {/* Mobile Nav */}
      <div className="md:hidden border-t border-gray-200">
        <div className="flex overflow-x-auto">
          {navLinks.map((link) => {
            const Icon = link.icon;
            const active = isActive(link.to);

            return (
              <Link
                key={link.to}
                to={link.to}
                className={`flex flex-col items-center gap-1 px-4 py-3 min-w-max ${active
                  ? 'text-[#FF6B35] border-b-2 border-[#FF6B35]'
                  : 'text-[#6B7280]'
                  }`}
              >
                <Icon size={20} />
                <span className="text-xs font-medium">{link.label}</span>
              </Link>
            );
          })}
        </div>
      </div>
    </nav>
  );
}