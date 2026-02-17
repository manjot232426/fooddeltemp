import { useState } from 'react';
import { Link, useNavigate } from 'react-router';
import { Eye, EyeOff, UtensilsCrossed, Check, X } from 'lucide-react';
import { Button } from '../components/Button';
import { Input } from '../components/Input';
import authService from '../services/authService';
import { sessionAPI } from '../utils/api';
import { toast } from 'sonner';

export function Register() {
  const navigate = useNavigate();
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [formData, setFormData] = useState({
    name: '',
    email: '',
    password: '',
    confirmPassword: '',
    role: 'CUSTOMER',
    termsAccepted: false
  });

  const passwordStrength = (password) => {
    let strength = 0;
    if (password.length >= 8) strength++;
    if (/[a-z]/.test(password) && /[A-Z]/.test(password)) strength++;
    if (/\d/.test(password)) strength++;
    if (/[^a-zA-Z\d]/.test(password)) strength++;
    return strength;
  };

  const strength = passwordStrength(formData.password);
  const passwordsMatch = formData.password && formData.password === formData.confirmPassword;

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (formData.password !== formData.confirmPassword) {
      toast.error('Passwords do not match');
      return;
    }

    if (!formData.termsAccepted) {
      toast.error('Please accept the terms and conditions');
      return;
    }

    setLoading(true);

    try {
      const user = await authService.register(
        formData.name,
        formData.email,
        formData.password,
        formData.role
      );
      
      // Auto login after registration
      const loginResult = await authService.login(formData.email, formData.password);
      sessionAPI.setCurrentUser(loginResult);
      
      toast.success('Registration successful!');
      navigate('/restaurants');
    } catch (error) {
      toast.error(error.message || 'Registration failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex">
      {/* Left Side - Image */}
      <div className="hidden lg:block lg:w-1/2 bg-gradient-to-br from-[#004E89] to-[#FF6B35] relative overflow-hidden">
        <div className="absolute inset-0 flex items-center justify-center">
          <div className="text-center text-white p-12">
            <UtensilsCrossed className="w-24 h-24 mx-auto mb-6" />
            <h1 className="text-5xl font-bold mb-4">Join FoodExpress</h1>
            <p className="text-xl opacity-90">Start your food delivery journey today</p>
          </div>
        </div>
        <div className="absolute inset-0 opacity-20">
          <img 
            src="https://images.unsplash.com/photo-1498837167922-ddd27525d352?w=1200&q=80" 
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

          <div className="bg-white rounded-2xl shadow-xl p-6 sm:p-8 max-h-[calc(100vh-4rem)] overflow-y-auto">
            <h2 className="text-2xl font-bold text-[#1F2937] mb-2">Create Account</h2>
            <p className="text-[#6B7280] mb-6">Join FoodExpress community</p>

            <form onSubmit={handleSubmit} className="space-y-4">
              <Input
                label="Full Name"
                type="text"
                placeholder="John Doe"
                value={formData.name}
                onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                required
              />

              <Input
                label="Email Address"
                type="email"
                placeholder="your@email.com"
                value={formData.email}
                onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                required
              />

              <div>
                <label className="block text-sm font-medium text-[#1F2937] mb-1">
                  I want to register as
                </label>
                <select
                  value={formData.role}
                  onChange={(e) => setFormData({ ...formData, role: e.target.value })}
                  className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-[#FF6B35] focus:border-transparent outline-none"
                >
                  <option value="CUSTOMER">Customer</option>
                  <option value="OWNER">Restaurant Owner</option>
                  <option value="AGENT">Delivery Agent</option>
                </select>
              </div>

              <div className="relative">
                <Input
                  label="Password"
                  type={showPassword ? 'text' : 'password'}
                  placeholder="Create a strong password"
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

              {formData.password && (
                <div className="space-y-2">
                  <div className="flex gap-1">
                    {[...Array(4)].map((_, i) => (
                      <div
                        key={i}
                        className={`h-1.5 flex-1 rounded-full transition-colors ${
                          i < strength
                            ? strength === 1
                              ? 'bg-[#EF4444]'
                              : strength === 2
                              ? 'bg-[#F59E0B]'
                              : strength === 3
                              ? 'bg-[#10B981]'
                              : 'bg-[#10B981]'
                            : 'bg-gray-200'
                        }`}
                      />
                    ))}
                  </div>
                  <p className="text-xs text-[#6B7280]">
                    Password strength: {
                      strength === 1 ? 'Weak' :
                      strength === 2 ? 'Fair' :
                      strength === 3 ? 'Good' :
                      strength === 4 ? 'Strong' : 'Too short'
                    }
                  </p>
                </div>
              )}

              <div className="relative">
                <Input
                  label="Confirm Password"
                  type={showConfirmPassword ? 'text' : 'password'}
                  placeholder="Confirm your password"
                  value={formData.confirmPassword}
                  onChange={(e) => setFormData({ ...formData, confirmPassword: e.target.value })}
                  required
                />
                <button
                  type="button"
                  onClick={() => setShowConfirmPassword(!showConfirmPassword)}
                  className="absolute right-3 top-9 text-gray-500 hover:text-gray-700"
                >
                  {showConfirmPassword ? <EyeOff size={20} /> : <Eye size={20} />}
                </button>
                {formData.confirmPassword && (
                  <div className="absolute right-12 top-9">
                    {passwordsMatch ? (
                      <Check size={20} className="text-[#10B981]" />
                    ) : (
                      <X size={20} className="text-[#EF4444]" />
                    )}
                  </div>
                )}
              </div>

              <label className="flex items-start">
                <input
                  type="checkbox"
                  checked={formData.termsAccepted}
                  onChange={(e) => setFormData({ ...formData, termsAccepted: e.target.checked })}
                  className="w-4 h-4 mt-1 text-[#FF6B35] border-gray-300 rounded focus:ring-[#FF6B35]"
                />
                <span className="ml-2 text-sm text-[#6B7280]">
                  I agree to the{' '}
                  <Link to="/terms" className="text-[#FF6B35] hover:underline">
                    Terms & Conditions
                  </Link>
                  {' '}and{' '}
                  <Link to="/privacy" className="text-[#FF6B35] hover:underline">
                    Privacy Policy
                  </Link>
                </span>
              </label>

              <Button type="submit" className="w-full" disabled={loading}>
                {loading ? 'Creating Account...' : 'Create Account'}
              </Button>
            </form>

            <div className="mt-6 text-center">
              <p className="text-sm text-[#6B7280]">
                Already have an account?{' '}
                <Link to="/login" className="text-[#FF6B35] hover:underline font-medium">
                  Sign in
                </Link>
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
