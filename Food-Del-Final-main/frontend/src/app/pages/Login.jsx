import { useState } from 'react';
import { Link, useNavigate } from 'react-router';
import { Eye, EyeOff, UtensilsCrossed } from 'lucide-react';
import { Button } from '../components/Button';
import { Input } from '../components/Input';
import authService from '../services/authService';
import { sessionAPI } from '../utils/api';
import { toast } from 'sonner';

export function Login() {
  const navigate = useNavigate();
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [formData, setFormData] = useState({
    email: '',
    password: '',
    rememberMe: false
  });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);

    try {
      // Call real backend API
      const user = await authService.login(formData.email, formData.password);
      
      // Store user in localStorage
      sessionAPI.setCurrentUser(user);
      
      toast.success('Login successful!');
      
      // Redirect based on role
      if (user.role === 'CUSTOMER') {
        navigate('/restaurants');
      } else if (user.role === 'OWNER') {
        navigate('/owner/dashboard');
      } else if (user.role === 'AGENT') {
        navigate('/agent/dashboard');
      } else if (user.role === 'ADMIN') {
        navigate('/admin/dashboard');
      }
    } catch (error) {
      toast.error(error.message || 'Login failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex">
      {/* Left Side - Image */}
      <div className="hidden lg:block lg:w-1/2 bg-gradient-to-br from-[#FF6B35] to-[#004E89] relative overflow-hidden">
        <div className="absolute inset-0 flex items-center justify-center">
          <div className="text-center text-white p-12">
            <UtensilsCrossed className="w-24 h-24 mx-auto mb-6" />
            <h1 className="text-5xl font-bold mb-4">FoodExpress</h1>
            <p className="text-xl opacity-90">Delicious food delivered to your doorstep</p>
          </div>
        </div>
        <div className="absolute inset-0 opacity-20">
          <img 
            src="https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=1200&q=80" 
            alt="Food" 
            className="w-full h-full object-cover"
          />
        </div>
      </div>

      {/* Right Side - Form */}
      <div className="w-full lg:w-1/2 flex items-center justify-center p-4 sm:p-8 bg-[#F9FAFB]">
        <div className="w-full max-w-md">
          <div className="text-center mb-8 lg:hidden">
            <UtensilsCrossed className="w-16 h-16 mx-auto mb-4 text-[#FF6B35]" />
            <h1 className="text-3xl font-bold text-[#004E89]">FoodExpress</h1>
          </div>

          <div className="bg-white rounded-2xl shadow-xl p-6 sm:p-8">
            <h2 className="text-2xl font-bold text-[#1F2937] mb-2">Welcome Back</h2>
            <p className="text-[#6B7280] mb-6">Sign in to continue to FoodExpress</p>

            <form onSubmit={handleSubmit} className="space-y-4">
              <Input
                label="Email Address"
                type="email"
                placeholder="your@email.com"
                value={formData.email}
                onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                required
              />

              <div className="relative">
                <Input
                  label="Password"
                  type={showPassword ? 'text' : 'password'}
                  placeholder="Enter your password"
                  value={formData.password}
                  onChange={(e) => setFormData({ ...formData, password: e.target.value })}
                  required
                />
                <button
                  type="button"
                  onClick={() => setShowPassword(!showPassword)}
                  className="absolute right-3 top-9 text-gray-500 hover:text-gray-700"
                >
                  {showPassword ? <EyeOff size={20} /> : <Eye size={20} />}
                </button>
              </div>

              <div className="flex items-center justify-between">
                <label className="flex items-center">
                  <input
                    type="checkbox"
                    checked={formData.rememberMe}
                    onChange={(e) => setFormData({ ...formData, rememberMe: e.target.checked })}
                    className="w-4 h-4 text-[#FF6B35] border-gray-300 rounded focus:ring-[#FF6B35]"
                  />
                  <span className="ml-2 text-sm text-[#6B7280]">Remember me</span>
                </label>
                <Link to="/forgot-password" className="text-sm text-[#FF6B35] hover:underline">
                  Forgot password?
                </Link>
              </div>

              <Button type="submit" className="w-full" disabled={loading}>
                {loading ? 'Signing in...' : 'Sign In'}
              </Button>
            </form>

            <div className="mt-6 text-center">
              <p className="text-sm text-[#6B7280]">
                Don't have an account?{' '}
                <Link to="/register" className="text-[#FF6B35] hover:underline font-medium">
                  Register now
                </Link>
              </p>
            </div>

            <div className="mt-6 pt-6 border-t border-gray-200">
              <p className="text-xs text-[#6B7280] text-center mb-2">Demo Credentials:</p>
              <div className="grid grid-cols-2 gap-2 text-xs">
                <div className="p-2 bg-gray-50 rounded">
                  <div className="font-medium">Customer</div>
                  <div>customer@fooddel.com</div>
                </div>
                <div className="p-2 bg-gray-50 rounded">
                  <div className="font-medium">Owner</div>
                  <div>owner@fooddel.com</div>
                </div>
                <div className="p-2 bg-gray-50 rounded">
                  <div className="font-medium">Agent</div>
                  <div>agent@fooddel.com</div>
                </div>
                <div className="p-2 bg-gray-50 rounded">
                  <div className="font-medium">Admin</div>
                  <div>admin@fooddel.com</div>
                </div>
              </div>
              <p className="text-xs text-center text-[#6B7280] mt-2">Password: customer123 / owner123 / agent123 / admin123</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
