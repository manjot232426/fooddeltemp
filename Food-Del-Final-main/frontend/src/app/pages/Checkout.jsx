import { useState, useEffect } from 'react';
import { useNavigate, Link } from 'react-router';
import { ArrowLeft, MapPin, CreditCard, Wallet, DollarSign, Plus, Minus, Trash2 } from 'lucide-react';
import { Card } from '../components/Card';
import { Button } from '../components/Button';
import { Input } from '../components/Input';
import { cartAPI, sessionAPI } from '../utils/api';
import orderService from '../services/orderService';
import paymentService from '../services/paymentService';
import { toast } from 'sonner';

export function Checkout() {
  const navigate = useNavigate();
  const [cart, setCart] = useState(cartAPI.getCart());
  const [user] = useState(sessionAPI.getCurrentUser());
  const [loading, setLoading] = useState(false);
  const [formData, setFormData] = useState({
    address: '123 Customer St',
    apartment: 'Apt 4B',
    city: 'City',
    state: 'State',
    zipCode: '12345',
    phone: '+1234567890',
    paymentMethod: 'CARD',
    cardNumber: '',
    cardExpiry: '',
    cardCVV: ''
  });

  useEffect(() => {
    if (cart.items.length === 0) {
      navigate('/restaurants');
    }
  }, [cart, navigate]);

  const handleUpdateQuantity = (menuItemId, change) => {
    const item = cart.items.find(i => i.menuItemId === menuItemId);
    const newQuantity = item.quantity + change;
    const updatedCart = cartAPI.updateQuantity(menuItemId, newQuantity);
    setCart(updatedCart);
  };

  const handleRemoveItem = (menuItemId) => {
    const updatedCart = cartAPI.updateQuantity(menuItemId, 0);
    setCart(updatedCart);
    toast.success('Item removed from cart');
  };

  const subtotal = cart.items.reduce((sum, item) => sum + (item.price * item.quantity), 0);
  const deliveryFee = 2.99;
  const tax = subtotal * 0.08;
  const total = subtotal + deliveryFee + tax;

  const handlePlaceOrder = async (e) => {
    e.preventDefault();

    if (!user) {
      toast.error('Please login to place an order');
      navigate('/login');
      return;
    }

    setLoading(true);

    try {
      // Create order using backend service
      const orderData = {
        customerId: user.userId || user.id,
        restaurantId: cart.restaurantId,
        items: cart.items.map(item => ({
          menuItemId: item.menuItemId,
          quantity: item.quantity,
          price: item.price
        })),
        deliveryAddress: `${formData.address}, ${formData.apartment}, ${formData.city}, ${formData.state} ${formData.zipCode}`,
        paymentMethod: formData.paymentMethod,
        totalAmount: total
      };

      const order = await orderService.create(orderData);

      // Create payment record
      await paymentService.createPayment({
        orderId: order.id,
        userId: user.userId || user.id,
        amount: total,
        paymentMethod: formData.paymentMethod,
        paymentOptionId: formData.paymentMethod === 'CARD' ? 1 : 2
      });

      // Clear cart
      cartAPI.clearCart();

      toast.success('Order placed successfully!');
      navigate(`/orders/${order.id}/track`);
    } catch (error) {
      console.error('Error placing order:', error);
      toast.error(error.message || 'Failed to place order');
    } finally {
      setLoading(false);
    }
  };


  if (cart.items.length === 0) {
    return null;
  }

  return (
    <div className="min-h-screen bg-[#F9FAFB]">
      {/* Header */}
      <div className="bg-white shadow-md sticky top-0 z-50">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between items-center h-16">
            <button
              onClick={() => navigate(-1)}
              className="flex items-center gap-2 text-[#1F2937] hover:text-[#FF6B35] transition-colors"
            >
              <ArrowLeft size={20} />
              Back
            </button>

            <h1 className="text-2xl font-bold text-[#FF6B35]">Checkout</h1>

            <div className="w-20"></div>
          </div>
        </div>
      </div>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          {/* Left Side - Forms */}
          <div className="lg:col-span-2 space-y-6">
            {/* Delivery Address */}
            <Card>
              <div className="p-6">
                <div className="flex items-center gap-3 mb-6">
                  <div className="w-10 h-10 bg-[#FF6B35] rounded-full flex items-center justify-center">
                    <MapPin size={20} className="text-white" />
                  </div>
                  <h2 className="text-xl font-bold text-[#1F2937]">Delivery Address</h2>
                </div>

                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  <div className="md:col-span-2">
                    <Input
                      label="Street Address"
                      value={formData.address}
                      onChange={(e) => setFormData({ ...formData, address: e.target.value })}
                      required
                    />
                  </div>
                  <Input
                    label="Apartment/Suite"
                    value={formData.apartment}
                    onChange={(e) => setFormData({ ...formData, apartment: e.target.value })}
                  />
                  <Input
                    label="Phone Number"
                    type="tel"
                    value={formData.phone}
                    onChange={(e) => setFormData({ ...formData, phone: e.target.value })}
                    required
                  />
                  <Input
                    label="City"
                    value={formData.city}
                    onChange={(e) => setFormData({ ...formData, city: e.target.value })}
                    required
                  />
                  <Input
                    label="State"
                    value={formData.state}
                    onChange={(e) => setFormData({ ...formData, state: e.target.value })}
                    required
                  />
                  <Input
                    label="ZIP Code"
                    value={formData.zipCode}
                    onChange={(e) => setFormData({ ...formData, zipCode: e.target.value })}
                    required
                  />
                </div>
              </div>
            </Card>

            {/* Payment Method */}
            <Card>
              <div className="p-6">
                <div className="flex items-center gap-3 mb-6">
                  <div className="w-10 h-10 bg-[#FF6B35] rounded-full flex items-center justify-center">
                    <CreditCard size={20} className="text-white" />
                  </div>
                  <h2 className="text-xl font-bold text-[#1F2937]">Payment Method</h2>
                </div>

                <div className="space-y-4">
                  <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <button
                      type="button"
                      onClick={() => setFormData({ ...formData, paymentMethod: 'CARD' })}
                      className={`p-4 border-2 rounded-lg transition-all ${formData.paymentMethod === 'CARD'
                        ? 'border-[#FF6B35] bg-[#FF6B35]/5'
                        : 'border-gray-300 hover:border-gray-400'
                        }`}
                    >
                      <CreditCard className="mx-auto mb-2" size={24} />
                      <div className="font-medium">Credit/Debit Card</div>
                    </button>

                    <button
                      type="button"
                      onClick={() => setFormData({ ...formData, paymentMethod: 'CASH' })}
                      className={`p-4 border-2 rounded-lg transition-all ${formData.paymentMethod === 'CASH'
                        ? 'border-[#FF6B35] bg-[#FF6B35]/5'
                        : 'border-gray-300 hover:border-gray-400'
                        }`}
                    >
                      <DollarSign className="mx-auto mb-2" size={24} />
                      <div className="font-medium">Cash on Delivery</div>
                    </button>

                    <button
                      type="button"
                      onClick={() => setFormData({ ...formData, paymentMethod: 'WALLET' })}
                      className={`p-4 border-2 rounded-lg transition-all ${formData.paymentMethod === 'WALLET'
                        ? 'border-[#FF6B35] bg-[#FF6B35]/5'
                        : 'border-gray-300 hover:border-gray-400'
                        }`}
                    >
                      <Wallet className="mx-auto mb-2" size={24} />
                      <div className="font-medium">Digital Wallet</div>
                    </button>
                  </div>

                  {formData.paymentMethod === 'CARD' && (
                    <div className="mt-4 space-y-4 p-4 bg-gray-50 rounded-lg">
                      <Input
                        label="Card Number"
                        placeholder="1234 5678 9012 3456"
                        value={formData.cardNumber}
                        onChange={(e) => setFormData({ ...formData, cardNumber: e.target.value })}
                      />
                      <div className="grid grid-cols-2 gap-4">
                        <Input
                          label="Expiry Date"
                          placeholder="MM/YY"
                          value={formData.cardExpiry}
                          onChange={(e) => setFormData({ ...formData, cardExpiry: e.target.value })}
                        />
                        <Input
                          label="CVV"
                          placeholder="123"
                          type="password"
                          maxLength="3"
                          value={formData.cardCVV}
                          onChange={(e) => setFormData({ ...formData, cardCVV: e.target.value })}
                        />
                      </div>
                    </div>
                  )}
                </div>
              </div>
            </Card>
          </div>

          {/* Right Side - Order Summary */}
          <div className="lg:col-span-1">
            <Card className="sticky top-24">
              <div className="p-6">
                <h2 className="text-xl font-bold text-[#1F2937] mb-6">Order Summary</h2>

                {/* Cart Items */}
                <div className="space-y-4 mb-6 max-h-96 overflow-y-auto">
                  {cart.items.map(item => (
                    <div key={item.menuItemId} className="flex gap-3 pb-4 border-b border-gray-200">
                      <div className="flex-1">
                        <h4 className="font-medium text-[#1F2937] mb-2">{item.name}</h4>
                        <p className="text-sm text-[#FF6B35] font-medium mb-2">
                          ${item.price.toFixed(2)}
                        </p>
                        <div className="flex items-center gap-2">
                          <button
                            onClick={() => handleUpdateQuantity(item.menuItemId, -1)}
                            className="w-7 h-7 rounded-full border border-gray-300 flex items-center justify-center hover:border-[#FF6B35] hover:text-[#FF6B35]"
                          >
                            <Minus size={14} />
                          </button>
                          <span className="text-sm font-medium min-w-[2rem] text-center">
                            {item.quantity}
                          </span>
                          <button
                            onClick={() => handleUpdateQuantity(item.menuItemId, 1)}
                            className="w-7 h-7 rounded-full border border-gray-300 flex items-center justify-center hover:border-[#FF6B35] hover:text-[#FF6B35]"
                          >
                            <Plus size={14} />
                          </button>
                          <button
                            onClick={() => handleRemoveItem(item.menuItemId)}
                            className="ml-auto text-[#EF4444] hover:text-[#dc2626]"
                          >
                            <Trash2 size={16} />
                          </button>
                        </div>
                      </div>
                      <div className="text-right">
                        <p className="font-medium text-[#1F2937]">
                          ${(item.price * item.quantity).toFixed(2)}
                        </p>
                      </div>
                    </div>
                  ))}
                </div>

                {/* Price Breakdown */}
                <div className="space-y-3 mb-6 pb-6 border-b border-gray-200">
                  <div className="flex justify-between text-[#6B7280]">
                    <span>Subtotal</span>
                    <span>${subtotal.toFixed(2)}</span>
                  </div>
                  <div className="flex justify-between text-[#6B7280]">
                    <span>Delivery Fee</span>
                    <span>${deliveryFee.toFixed(2)}</span>
                  </div>
                  <div className="flex justify-between text-[#6B7280]">
                    <span>Tax (8%)</span>
                    <span>${tax.toFixed(2)}</span>
                  </div>
                </div>

                {/* Total */}
                <div className="flex justify-between items-center mb-6">
                  <span className="text-lg font-bold text-[#1F2937]">Total</span>
                  <span className="text-2xl font-bold text-[#FF6B35]">
                    ${total.toFixed(2)}
                  </span>
                </div>

                {/* Place Order Button */}
                <Button
                  onClick={handlePlaceOrder}
                  disabled={loading}
                  className="w-full"
                >
                  {loading ? 'Placing Order...' : 'Place Order'}
                </Button>

                <p className="text-xs text-[#6B7280] text-center mt-4">
                  By placing this order, you agree to our Terms & Conditions
                </p>
              </div>
            </Card>
          </div>
        </div>
      </div>
    </div>
  );
}