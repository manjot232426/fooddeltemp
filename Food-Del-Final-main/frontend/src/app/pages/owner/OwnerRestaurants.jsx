import { useState, useEffect } from 'react';
import { Plus, Edit, TrendingUp, MapPin, Phone, Clock } from 'lucide-react';
import { Card } from '../../components/Card';
import { Button } from '../../components/Button';
import { Badge } from '../../components/Badge';
import { Input } from '../../components/Input';
import { OwnerNav } from '../../components/OwnerNav';
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogFooter,
} from '../../components/ui/dialog';
import restaurantService from '../../services/restaurantService';
import { sessionAPI } from '../../utils/api';
import { toast } from 'sonner';

export function OwnerRestaurants() {
  const [restaurants, setRestaurants] = useState([]);
  const [loading, setLoading] = useState(true);
  const [user] = useState(sessionAPI.getCurrentUser());
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingRestaurant, setEditingRestaurant] = useState(null);
  const [formData, setFormData] = useState({
    name: '',
    address: '',
    phone: '',
    cuisineType: '',
    imageUrl: '',
    description: '',
    deliveryTime: 30,
    minimumOrder: 10.00
  });

  useEffect(() => {
    loadRestaurants();
  }, []);

  const loadRestaurants = async () => {
    if (!user) {
      toast.error('Please login to view restaurants');
      return;
    }

    try {
      setLoading(true);
      const ownerId = user.userId || user.id;
      const data = await restaurantService.getByOwner(ownerId);
      setRestaurants(data);
    } catch (error) {
      console.error('Error loading restaurants:', error);
      toast.error(error.message || 'Failed to load restaurants');
    } finally {
      setLoading(false);
    }
  };

  const toggleRestaurantStatus = async (id, currentStatus) => {
    try {
      const newStatus = currentStatus === 'OPEN';
      await restaurantService.updateStatus(id, newStatus);

      // Update local state
      setRestaurants(restaurants.map(restaurant => {
        if (restaurant.id === id) {
          return {
            ...restaurant,
            active: newStatus,
            status: newStatus ? 'OPEN' : 'CLOSED'
          };
        }
        return restaurant;
      }));

      toast.success(`Restaurant ${newStatus ? 'opened' : 'closed'} successfully`);
    } catch (error) {
      console.error('Error updating restaurant status:', error);
      toast.error(error.message || 'Failed to update restaurant status');
    }
  };

  const handleInputChange = (e) => {
    const { name, value, type } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: type === 'number' ? parseFloat(value) : value
    }));
  };

  const openAddModal = () => {
    setEditingRestaurant(null);
    setFormData({
      name: '',
      address: '',
      phone: '',
      cuisineType: '',
      imageUrl: '',
      description: '',
      deliveryTime: 30,
      minimumOrder: 10.00
    });
    setIsModalOpen(true);
  };

  const openEditModal = (restaurant) => {
    setEditingRestaurant(restaurant);
    setFormData({
      name: restaurant.name,
      address: restaurant.address,
      phone: restaurant.phone,
      cuisineType: restaurant.cuisineType,
      imageUrl: restaurant.imageUrl || '',
      description: restaurant.description || '',
      deliveryTime: restaurant.deliveryTime || 30,
      minimumOrder: restaurant.minimumOrder || 10.00
    });
    setIsModalOpen(true);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    // Basic validation
    if (!formData.name || !formData.address || !formData.phone || !formData.cuisineType) {
      toast.error('Please fill in all required fields');
      return;
    }

    try {
      // Don't send ownerId - backend will set it from auth context
      const payload = {
        name: formData.name,
        address: formData.address,
        phone: formData.phone.replace(/\D/g, ''), // Remove non-digits from phone
        cuisineType: formData.cuisineType,
        description: formData.description || '',
        deliveryTime: formData.deliveryTime || 30,
        minimumOrder: formData.minimumOrder || 10.00,
        imageUrl: formData.imageUrl || ''
      };

      if (editingRestaurant) {
        // Update
        const updatedRestaurant = await restaurantService.update(editingRestaurant.id, payload);
        setRestaurants(restaurants.map(r => r.id === updatedRestaurant.id ? updatedRestaurant : r));
        toast.success('Restaurant updated successfully');
      } else {
        // Create
        const newRestaurant = await restaurantService.create(payload);
        setRestaurants([...restaurants, newRestaurant]);
        toast.success('Restaurant created successfully');
      }
      setIsModalOpen(false);
    } catch (error) {
      console.error('Error saving restaurant:', error);
      toast.error(error.message || 'Failed to save restaurant');
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-[#F9FAFB] flex items-center justify-center">
        <div className="text-[#6B7280]">Loading...</div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-[#F9FAFB]">
      <OwnerNav />
      <div className="p-6">
        <div className="max-w-7xl mx-auto">
          {/* Header */}
          <div className="mb-8">
            <h1 className="text-3xl font-bold text-[#1F2937] mb-2">My Restaurants</h1>
            <p className="text-[#6B7280]">Manage your restaurant locations</p>
          </div>

          {/* Add New Restaurant Button */}
          <div className="flex justify-end mb-6">
            <Button onClick={openAddModal} className="bg-[#FF6B35] hover:bg-[#FF5722] text-white">
              <Plus className="w-5 h-5 mr-2" />
              Add New Restaurant
            </Button>
          </div>

          {/* Restaurants Grid */}
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            {restaurants.map((restaurant) => (
              <Card key={restaurant.id} className="overflow-hidden">
                <div className="flex flex-col sm:flex-row">
                  {/* Restaurant Image */}
                  <div className="sm:w-48 h-48 sm:h-auto flex-shrink-0">
                    <img
                      src={restaurant.imageUrl}
                      alt={restaurant.name}
                      className="w-full h-full object-cover"
                    />
                  </div>

                  {/* Restaurant Details */}
                  <div className="flex-1 p-6">
                    <div className="flex justify-between items-start mb-4">
                      <div>
                        <h3 className="text-xl font-bold text-[#1F2937] mb-2">{restaurant.name}</h3>
                        <Badge variant={restaurant.status === 'OPEN' ? 'success' : 'default'}>
                          {restaurant.status}
                        </Badge>
                      </div>
                      <div className="flex items-center">
                        <label className="relative inline-flex items-center cursor-pointer">
                          <input
                            type="checkbox"
                            checked={restaurant.active}
                            onChange={() => toggleRestaurantStatus(restaurant.id, restaurant.status)}
                            className="sr-only peer"
                          />
                          <div className="w-11 h-6 bg-[#D1D5DB] peer-focus:outline-none peer-focus:ring-4 peer-focus:ring-[#DBEAFE] rounded-full peer peer-checked:after:translate-x-full rtl:peer-checked:after:-translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:start-[2px] after:bg-white after:border-[#D1D5DB] after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-[#10B981]"></div>
                        </label>
                      </div>
                    </div>

                    <div className="space-y-2 mb-4">
                      <div className="flex items-start text-sm text-[#6B7280]">
                        <MapPin className="w-4 h-4 mr-2 mt-0.5 flex-shrink-0" />
                        <span>{restaurant.address}</span>
                      </div>
                      <div className="flex items-center text-sm text-[#6B7280]">
                        <Phone className="w-4 h-4 mr-2" />
                        <span>{restaurant.phone}</span>
                      </div>
                      <div className="flex items-center text-sm text-[#6B7280]">
                        <Clock className="w-4 h-4 mr-2" />
                        <span>{restaurant.cuisineType} Cuisine</span>
                      </div>
                    </div>

                    {/* Stats */}
                    <div className="grid grid-cols-3 gap-4 mb-4 p-4 bg-[#F9FAFB] rounded-lg">
                      <div>
                        <p className="text-xs text-[#6B7280] mb-1">Rating</p>
                        <p className="text-lg font-bold text-[#1F2937]">{restaurant.rating}</p>
                      </div>
                      <div>
                        <p className="text-xs text-[#6B7280] mb-1">Today Orders</p>
                        <p className="text-lg font-bold text-[#1F2937]">{restaurant.todayOrders}</p>
                      </div>
                      <div>
                        <p className="text-xs text-[#6B7280] mb-1">Today Revenue</p>
                        <p className="text-lg font-bold text-[#1F2937]">${restaurant.todayRevenue}</p>
                      </div>
                    </div>

                    {/* Action Buttons */}
                    <div className="flex gap-3">
                      <Button
                        onClick={() => openEditModal(restaurant)}
                        variant="outline"
                        className="flex-1 border-[#FF6B35] text-[#FF6B35] hover:bg-[#FF6B35] hover:text-white"
                      >
                        <Edit className="w-4 h-4 mr-2" />
                        Edit
                      </Button>
                      <Button
                        variant="outline"
                        className="flex-1 border-[#004E89] text-[#004E89] hover:bg-[#004E89] hover:text-white"
                      >
                        <TrendingUp className="w-4 h-4 mr-2" />
                        View Stats
                      </Button>
                    </div>
                  </div>
                </div>
              </Card>
            ))}
          </div>

          {/* Empty State */}
          {restaurants.length === 0 && (
            <Card className="p-12 text-center">
              <div className="max-w-md mx-auto">
                <div className="bg-[#F3F4F6] w-16 h-16 rounded-full flex items-center justify-center mx-auto mb-4">
                  <MapPin className="w-8 h-8 text-[#6B7280]" />
                </div>
                <h3 className="text-xl font-bold text-[#1F2937] mb-2">No Restaurants Yet</h3>
                <p className="text-[#6B7280] mb-6">
                  Get started by adding your first restaurant location
                </p>
                <Button onClick={openAddModal} className="bg-[#FF6B35] hover:bg-[#FF5722] text-white mb-6">
                  <Plus className="w-5 h-5 mr-2" />
                  Add Your First Restaurant
                </Button>

                {/* Quick Setup Instructions */}
                <div className="mt-6 p-4 bg-[#FEF3C7] rounded-lg text-left">
                  <p className="text-sm text-[#92400E] font-medium mb-2">Quick Setup for Testing:</p>
                  <p className="text-sm text-[#78350F] mb-2">
                    Run this command to create a test restaurant with menu items:
                  </p>
                  <code className="block p-3 bg-white rounded text-xs text-[#1F2937] font-mono">
                    .\setup-owner-simple.ps1
                  </code>
                  <p className="text-xs text-[#92400E] mt-2">
                    This will create "Bella Italia" restaurant with 12 menu items
                  </p>
                </div>
              </div>
            </Card>
          )}
        </div>
      </div>

      {/* Add/Edit Restaurant Modal */}
      <Dialog open={isModalOpen} onOpenChange={setIsModalOpen}>
        <DialogContent className="max-w-2xl max-h-[90vh] overflow-y-auto">
          <DialogHeader>
            <DialogTitle>{editingRestaurant ? 'Edit Restaurant' : 'Add New Restaurant'}</DialogTitle>
          </DialogHeader>
          <form onSubmit={handleSubmit}>
            <div className="grid gap-4 py-4">
              <div className="grid gap-2">
                <Input
                  label="Restaurant Name *"
                  name="name"
                  value={formData.name}
                  onChange={handleInputChange}
                  placeholder="e.g., Bella Italia"
                  required
                />
              </div>
              <div className="grid gap-2">
                <label className="block text-sm font-medium text-[#1F2937]">Description</label>
                <textarea
                  name="description"
                  value={formData.description}
                  onChange={handleInputChange}
                  className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-[#FF6B35] focus:border-transparent outline-none transition-all"
                  rows="3"
                  placeholder="Describe your restaurant..."
                />
              </div>
              <div className="grid gap-2">
                <Input
                  label="Address *"
                  name="address"
                  value={formData.address}
                  onChange={handleInputChange}
                  placeholder="123 Main St, City, State 12345"
                  required
                />
              </div>
              <div className="grid grid-cols-2 gap-4">
                <Input
                  label="Phone *"
                  name="phone"
                  value={formData.phone}
                  onChange={handleInputChange}
                  placeholder="5551234567 (10 digits)"
                  required
                />
                <Input
                  label="Cuisine Type *"
                  name="cuisineType"
                  value={formData.cuisineType}
                  onChange={handleInputChange}
                  placeholder="e.g., Italian, Chinese"
                  required
                />
              </div>
              <div className="grid grid-cols-2 gap-4">
                <Input
                  label="Delivery Time (minutes)"
                  name="deliveryTime"
                  type="number"
                  value={formData.deliveryTime}
                  onChange={handleInputChange}
                  placeholder="30"
                />
                <Input
                  label="Minimum Order ($)"
                  name="minimumOrder"
                  type="number"
                  step="0.01"
                  value={formData.minimumOrder}
                  onChange={handleInputChange}
                  placeholder="10.00"
                />
              </div>
              <div className="grid gap-2">
                <Input
                  label="Image URL"
                  name="imageUrl"
                  value={formData.imageUrl}
                  onChange={handleInputChange}
                  placeholder="https://images.unsplash.com/..."
                />
                <p className="text-xs text-[#6B7280]">
                  Optional: Add a URL to an image of your restaurant
                </p>
              </div>
            </div>
            <DialogFooter>
              <Button type="button" variant="outline" onClick={() => setIsModalOpen(false)}>
                Cancel
              </Button>
              <Button type="submit" className="bg-[#FF6B35] hover:bg-[#FF5722] text-white">
                {editingRestaurant ? 'Save Changes' : 'Create Restaurant'}
              </Button>
            </DialogFooter>
          </form>
        </DialogContent>
      </Dialog>
    </div>
  );
}