import { useState, useEffect } from 'react';
import { Search, Plus, Edit, Trash2, CheckCircle, XCircle, Star } from 'lucide-react';
import { Card } from '../../components/Card';
import { Button } from '../../components/Button';
import { Badge } from '../../components/Badge';
import { AdminNav } from '../../components/AdminNav';
import restaurantService from '../../services/restaurantService';
import { toast } from 'sonner';

export function AdminRestaurants() {
  const [restaurants, setRestaurants] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchQuery, setSearchQuery] = useState('');
  const [statusFilter, setStatusFilter] = useState('ALL');

  useEffect(() => {
    loadRestaurants();
  }, []);

  const loadRestaurants = async () => {
    try {
      const data = await restaurantService.getAll();
      setRestaurants(data);
    } catch (error) {
      console.error('Error loading restaurants:', error);
      toast.error('Failed to load restaurants');
    } finally {
      setLoading(false);
    }
  };

  const handleToggleActive = async (restaurantId, currentStatus) => {
    try {
      await restaurantService.updateStatus(restaurantId, !currentStatus);
      toast.success(`Restaurant ${currentStatus ? 'deactivated' : 'activated'} successfully`);
      loadRestaurants();
    } catch (error) {
      console.error('Error updating restaurant:', error);
      toast.error('Failed to update restaurant status');
    }
  };

  const handleDeleteRestaurant = async (restaurantId) => {
    if (!confirm('Are you sure you want to delete this restaurant? This action cannot be undone.')) return;

    try {
      await restaurantService.delete(restaurantId);
      toast.success('Restaurant deleted successfully');
      loadRestaurants();
    } catch (error) {
      console.error('Error deleting restaurant:', error);
      toast.error('Failed to delete restaurant');
    }
  };

  const filteredRestaurants = restaurants.filter(restaurant => {
    const matchesSearch = restaurant.name.toLowerCase().includes(searchQuery.toLowerCase()) ||
      restaurant.cuisineType.toLowerCase().includes(searchQuery.toLowerCase());
    const matchesStatus = statusFilter === 'ALL' ||
      (statusFilter === 'ACTIVE' && restaurant.active) ||
      (statusFilter === 'INACTIVE' && !restaurant.active);
    return matchesSearch && matchesStatus;
  });

  return (
    <div className="min-h-screen bg-[#F9FAFB]">
      <AdminNav />
      <div className="p-6">
        <div className="max-w-7xl mx-auto">
          {/* Header */}
          <div className="mb-8">
            <h1 className="text-3xl font-bold text-[#1F2937] mb-2">Restaurant Management</h1>
            <p className="text-[#6B7280]">Manage and monitor all restaurants on the platform</p>
          </div>

          <Card>
            <div className="p-6">
              {/* Search and Filters */}
              <div className="flex flex-col md:flex-row gap-4 mb-6">
                <div className="flex-1 flex gap-2">
                  <div className="relative flex-1">
                    <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-[#6B7280]" size={20} />
                    <input
                      type="text"
                      placeholder="Search by name or cuisine..."
                      value={searchQuery}
                      onChange={(e) => setSearchQuery(e.target.value)}
                      className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-[#FF6B35] focus:border-transparent"
                    />
                  </div>
                </div>

                <div className="flex gap-2">
                  <select
                    value={statusFilter}
                    onChange={(e) => setStatusFilter(e.target.value)}
                    className="px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-[#FF6B35] focus:border-transparent"
                  >
                    <option value="ALL">All Status</option>
                    <option value="ACTIVE">Active</option>
                    <option value="INACTIVE">Inactive</option>
                  </select>

                  <Button variant="outline" className="gap-2">
                    <Plus size={18} />
                    Add Restaurant
                  </Button>
                </div>
              </div>

              {/* Restaurants Table */}
              {loading ? (
                <div className="text-center py-12">
                  <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-[#FF6B35] mx-auto mb-4"></div>
                  <p className="text-[#6B7280]">Loading restaurants...</p>
                </div>
              ) : filteredRestaurants.length === 0 ? (
                <div className="text-center py-12">
                  <p className="text-[#6B7280] mb-4">No restaurants found</p>
                </div>
              ) : (
                <div className="overflow-x-auto">
                  <table className="w-full">
                    <thead>
                      <tr className="border-b border-gray-200">
                        <th className="text-left py-3 px-4 text-sm font-medium text-[#6B7280]">Restaurant</th>
                        <th className="text-left py-3 px-4 text-sm font-medium text-[#6B7280]">Cuisine</th>
                        <th className="text-left py-3 px-4 text-sm font-medium text-[#6B7280]">Rating</th>
                        <th className="text-left py-3 px-4 text-sm font-medium text-[#6B7280]">Status</th>
                        <th className="text-left py-3 px-4 text-sm font-medium text-[#6B7280]">Delivery Fee</th>
                        <th className="text-left py-3 px-4 text-sm font-medium text-[#6B7280]">Contact</th>
                        <th className="text-right py-3 px-4 text-sm font-medium text-[#6B7280]">Actions</th>
                      </tr>
                    </thead>
                    <tbody>
                      {filteredRestaurants.map((restaurant) => (
                        <tr key={restaurant.id} className="border-b border-gray-100 hover:bg-gray-50">
                          <td className="py-4 px-4">
                            <div className="flex items-center gap-3">
                              <img
                                src={restaurant.imageUrl}
                                alt={restaurant.name}
                                className="w-12 h-12 rounded-lg object-cover"
                              />
                              <div>
                                <p className="font-medium text-[#1F2937]">{restaurant.name}</p>
                                <p className="text-sm text-[#6B7280]">{restaurant.address}</p>
                              </div>
                            </div>
                          </td>
                          <td className="py-4 px-4 text-[#6B7280]">{restaurant.cuisineType}</td>
                          <td className="py-4 px-4">
                            <div className="flex items-center gap-1">
                              <Star className="text-amber-400 fill-amber-400" size={16} />
                              <span className="font-medium text-[#1F2937]">{restaurant.rating}</span>
                            </div>
                          </td>
                          <td className="py-4 px-4">
                            <Badge variant={restaurant.active ? 'success' : 'default'}>
                              {restaurant.active ? 'Active' : 'Inactive'}
                            </Badge>
                          </td>
                          <td className="py-4 px-4 text-[#1F2937]">
                            ${restaurant.deliveryFee.toFixed(2)}
                          </td>
                          <td className="py-4 px-4 text-[#6B7280] text-sm">
                            {restaurant.phone}
                          </td>
                          <td className="py-4 px-4">
                            <div className="flex justify-end gap-2">
                              <button
                                onClick={() => handleToggleActive(restaurant.id, restaurant.active)}
                                className={`p-2 rounded-lg transition-colors ${restaurant.active
                                    ? 'text-red-600 hover:bg-red-50'
                                    : 'text-green-600 hover:bg-green-50'
                                  }`}
                                title={restaurant.active ? 'Deactivate' : 'Activate'}
                              >
                                {restaurant.active ? <XCircle size={18} /> : <CheckCircle size={18} />}
                              </button>
                              <button
                                onClick={() => toast.info('Edit feature coming soon')}
                                className="p-2 text-[#6B7280] hover:text-[#FF6B35] hover:bg-gray-100 rounded-lg transition-colors"
                                title="Edit"
                              >
                                <Edit size={18} />
                              </button>
                              <button
                                onClick={() => handleDeleteRestaurant(restaurant.id)}
                                className="p-2 text-[#6B7280] hover:text-red-600 hover:bg-red-50 rounded-lg transition-colors"
                                title="Delete"
                              >
                                <Trash2 size={18} />
                              </button>
                            </div>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}

              {/* Stats */}
              {!loading && (
                <div className="mt-6 pt-6 border-t border-gray-200">
                  <div className="grid grid-cols-3 gap-4">
                    <div className="text-center">
                      <p className="text-2xl font-bold text-[#FF6B35]">{restaurants.length}</p>
                      <p className="text-sm text-[#6B7280]">Total Restaurants</p>
                    </div>
                    <div className="text-center">
                      <p className="text-2xl font-bold text-green-600">
                        {restaurants.filter(r => r.active).length}
                      </p>
                      <p className="text-sm text-[#6B7280]">Active</p>
                    </div>
                    <div className="text-center">
                      <p className="text-2xl font-bold text-gray-600">
                        {restaurants.filter(r => !r.active).length}
                      </p>
                      <p className="text-sm text-[#6B7280]">Inactive</p>
                    </div>
                  </div>
                </div>
              )}
            </div>
          </Card>
        </div>
      </div>
    </div>
  );
}
