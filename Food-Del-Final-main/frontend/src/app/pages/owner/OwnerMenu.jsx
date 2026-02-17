import { useState, useEffect } from 'react';
import { Plus, Edit, Trash2, Search, DollarSign } from 'lucide-react';
import { Card } from '../../components/Card';
import { Button } from '../../components/Button';
import { Badge } from '../../components/Badge';
import { OwnerNav } from '../../components/OwnerNav';
import { Input } from '../../components/Input';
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

export function OwnerMenu() {
  const [restaurants, setRestaurants] = useState([]);
  const [selectedRestaurant, setSelectedRestaurant] = useState(null);
  const [menuItems, setMenuItems] = useState([]);
  const [selectedCategory, setSelectedCategory] = useState('All');
  const [searchQuery, setSearchQuery] = useState('');
  const [loading, setLoading] = useState(true);
  const [user] = useState(sessionAPI.getCurrentUser());

  // Modal State
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingItem, setEditingItem] = useState(null);
  const [formData, setFormData] = useState({
    name: '',
    description: '',
    price: '',
    category: '',
    imageUrl: '',
    isVeg: false,
    available: true
  });

  useEffect(() => {
    loadRestaurants();
  }, []);

  useEffect(() => {
    if (selectedRestaurant) {
      loadMenuItems();
    }
  }, [selectedRestaurant]);

  const loadRestaurants = async () => {
    if (!user) return;

    try {
      const ownerId = user.userId || user.id;
      const data = await restaurantService.getByOwner(ownerId);
      setRestaurants(data);
      if (data && data.length > 0) {
        setSelectedRestaurant(data[0].id);
      }
    } catch (error) {
      console.error('Error loading restaurants:', error);
      toast.error(error.message || 'Failed to load restaurants');
    } finally {
      setLoading(false);
    }
  };

  const loadMenuItems = async () => {
    try {
      const data = await restaurantService.getMenu(selectedRestaurant);
      setMenuItems(data);
    } catch (error) {
      console.error('Error loading menu:', error);
      toast.error(error.message || 'Failed to load menu items');
    }
  };

  const categories = ['All', ...new Set(menuItems.map(item => item.category))];

  const filteredItems = menuItems.filter(item => {
    const matchesCategory = selectedCategory === 'All' || item.category === selectedCategory;
    const matchesSearch = item.name.toLowerCase().includes(searchQuery.toLowerCase()) ||
      item.description.toLowerCase().includes(searchQuery.toLowerCase());
    return matchesCategory && matchesSearch;
  });

  const toggleAvailability = async (id, currentAvailability) => {
    try {
      await restaurantService.updateMenuItemStatus(id, !currentAvailability);

      // Update local state
      setMenuItems(menuItems.map(item =>
        item.id === id ? { ...item, available: !item.available } : item
      ));

      toast.success('Menu item availability updated');
    } catch (error) {
      console.error('Error updating availability:', error);
      toast.error(error.message || 'Failed to update availability');
    }
  };

  const deleteMenuItem = async (id) => {
    if (!confirm('Are you sure you want to delete this menu item?')) return;

    try {
      await restaurantService.deleteMenuItem(id);
      setMenuItems(menuItems.filter(item => item.id !== id));
      toast.success('Menu item deleted successfully');
    } catch (error) {
      console.error('Error deleting menu item:', error);
      toast.error(error.message || 'Failed to delete menu item');
    }
  };

  const handleInputChange = (e) => {
    const { name, value, type, checked } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: type === 'checkbox' ? checked : value
    }));
  };

  const openAddModal = () => {
    setEditingItem(null);
    setFormData({
      name: '',
      description: '',
      price: '',
      category: '',
      imageUrl: '',
      isVeg: false,
      available: true
    });
    setIsModalOpen(true);
  };

  const openEditModal = (item) => {
    setEditingItem(item);
    setFormData({
      name: item.name,
      description: item.description,
      price: item.price,
      category: item.category,
      imageUrl: item.imageUrl,
      isVeg: item.isVeg,
      available: item.available
    });
    setIsModalOpen(true);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    // Basic validation
    if (!formData.name || !formData.price || !formData.category) {
      toast.error('Please fill in all required fields');
      return;
    }

    try {
      const payload = {
        ...formData,
        price: parseFloat(formData.price)
      };

      if (editingItem) {
        // Update
        const updatedItem = await restaurantService.updateMenuItem(editingItem.id, payload);
        setMenuItems(menuItems.map(item => item.id === updatedItem.id ? updatedItem : item));
        toast.success('Menu item updated successfully');
      } else {
        // Create
        if (!selectedRestaurant) {
          toast.error('No restaurant selected');
          return;
        }
        const newItem = await restaurantService.addMenuItem(selectedRestaurant, payload);
        setMenuItems([...menuItems, newItem]);
        toast.success('Menu item added successfully');
      }
      setIsModalOpen(false);
    } catch (error) {
      console.error('Error saving menu item:', error);
      toast.error(error.message || 'Failed to save menu item');
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-[#F9FAFB] flex items-center justify-center">
        <div className="text-[#6B7280]">Loading...</div>
      </div>
    );
  }

  // No restaurant found
  if (restaurants.length === 0) {
    return (
      <div className="min-h-screen bg-[#F9FAFB]">
        <OwnerNav />
        <div className="p-6">
          <div className="max-w-7xl mx-auto">
            <div className="mb-8">
              <h1 className="text-3xl font-bold text-[#1F2937] mb-2">Menu Management</h1>
              <p className="text-[#6B7280]">Add, edit, and manage your menu items</p>
            </div>

            <Card className="p-12 text-center">
              <div className="max-w-md mx-auto">
                <svg className="mx-auto h-12 w-12 text-[#9CA3AF]" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4" />
                </svg>
                <h3 className="mt-4 text-lg font-medium text-[#1F2937]">No Restaurant Found</h3>
                <p className="mt-2 text-[#6B7280]">
                  You need to create a restaurant before you can manage menu items.
                </p>
                <div className="mt-6">
                  <a
                    href="/owner/restaurants"
                    className="inline-flex items-center px-4 py-2 bg-[#FF6B35] text-white rounded-lg hover:bg-[#E55A2B] transition"
                  >
                    Go to Restaurants
                  </a>
                </div>
                <div className="mt-4 p-4 bg-[#FEF3C7] rounded-lg text-left">
                  <p className="text-sm text-[#92400E] font-medium">Quick Setup:</p>
                  <p className="text-sm text-[#78350F] mt-1">
                    Run this command to create test restaurant with menu:
                  </p>
                  <code className="block mt-2 p-2 bg-white rounded text-xs text-[#1F2937]">
                    .\setup-owner-simple.ps1
                  </code>
                </div>
              </div>
            </Card>
          </div>
        </div>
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
            <h1 className="text-3xl font-bold text-[#1F2937] mb-2">Menu Management</h1>
            <p className="text-[#6B7280]">Add, edit, and manage your menu items</p>
          </div>

          {/* Restaurant Selector and Add Button */}
          <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 mb-6">
            <div className="w-full sm:w-auto">
              <label className="block text-sm font-medium text-[#6B7280] mb-2">
                Select Restaurant
              </label>
              <select
                value={selectedRestaurant || ''}
                onChange={(e) => setSelectedRestaurant(Number(e.target.value))}
                className="w-full sm:w-64 px-4 py-2 border border-[#D1D5DB] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#FF6B35] focus:border-transparent"
              >
                {restaurants.map((restaurant) => (
                  <option key={restaurant.id} value={restaurant.id}>
                    {restaurant.name}
                  </option>
                ))}
              </select>
            </div>
            <Button
              onClick={openAddModal}
              className="bg-[#FF6B35] hover:bg-[#FF5722] text-white w-full sm:w-auto"
            >
              <Plus className="w-5 h-5 mr-2" />
              Add Menu Item
            </Button>
          </div>

          {/* Search and Category Filters */}
          <Card className="p-6 mb-6">
            <div className="flex flex-col lg:flex-row gap-4">
              {/* Search */}
              <div className="flex-1">
                <div className="relative">
                  <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 w-5 h-5 text-[#6B7280]" />
                  <input
                    type="text"
                    placeholder="Search menu items..."
                    value={searchQuery}
                    onChange={(e) => setSearchQuery(e.target.value)}
                    className="pl-10 w-full px-4 py-2 border border-[#D1D5DB] rounded-lg focus:outline-none focus:ring-2 focus:ring-[#FF6B35] focus:border-transparent"
                  />
                </div>
              </div>

              {/* Category Tabs */}
              <div className="flex gap-2 overflow-x-auto pb-2 lg:pb-0">
                {categories.map((category) => (
                  <button
                    key={category}
                    onClick={() => setSelectedCategory(category)}
                    className={`px-4 py-2 rounded-lg font-medium whitespace-nowrap transition ${selectedCategory === category
                      ? 'bg-[#FF6B35] text-white'
                      : 'bg-[#F3F4F6] text-[#6B7280] hover:bg-[#E5E7EB]'
                      }`}
                  >
                    {category}
                  </button>
                ))}
              </div>
            </div>
          </Card>

          {/* Menu Items Table */}
          <Card className="overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead className="bg-[#F9FAFB]">
                  <tr>
                    <th className="px-6 py-3 text-left text-xs font-medium text-[#6B7280] uppercase tracking-wider">
                      Item
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-[#6B7280] uppercase tracking-wider">
                      Category
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-[#6B7280] uppercase tracking-wider">
                      Price
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-[#6B7280] uppercase tracking-wider">
                      Status
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-[#6B7280] uppercase tracking-wider">
                      Available
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-[#6B7280] uppercase tracking-wider">
                      Actions
                    </th>
                  </tr>
                </thead>
                <tbody className="bg-white divide-y divide-[#E5E7EB]">
                  {filteredItems.map((item) => (
                    <tr key={item.id} className="hover:bg-[#F9FAFB]">
                      <td className="px-6 py-4">
                        <div className="flex items-center">
                          <img
                            src={item.imageUrl || 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c'}
                            alt={item.name}
                            className="w-12 h-12 rounded-lg object-cover mr-4"
                          />
                          <div>
                            <p className="font-medium text-[#1F2937]">{item.name}</p>
                            <p className="text-sm text-[#6B7280] line-clamp-1">{item.description}</p>
                          </div>
                        </div>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        <Badge variant="default">{item.category}</Badge>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap font-medium text-[#1F2937]">
                        <DollarSign className="w-4 h-4 mr-1 inline" />
                        {Number(item.price).toFixed(2)}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        <Badge variant={item.isVeg ? 'success' : 'default'}>
                          {item.isVeg ? 'Veg' : 'Non-Veg'}
                        </Badge>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        <label className="relative inline-flex items-center cursor-pointer">
                          <input
                            type="checkbox"
                            checked={item.available}
                            onChange={() => toggleAvailability(item.id, item.available)}
                            className="sr-only peer"
                          />
                          <div className="w-11 h-6 bg-[#D1D5DB] peer-focus:outline-none peer-focus:ring-4 peer-focus:ring-[#DBEAFE] rounded-full peer peer-checked:after:translate-x-full rtl:peer-checked:after:-translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:start-[2px] after:bg-white after:border-[#D1D5DB] after:border after:rounded-full after:h-5 after:w-5 after:transition-all peer-checked:bg-[#10B981]"></div>
                        </label>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        <div className="flex gap-2">
                          <button
                            onClick={() => openEditModal(item)}
                            className="text-[#FF6B35] hover:text-[#FF5722] p-2 hover:bg-[#FEE2E2] rounded-lg transition"
                            title="Edit"
                          >
                            <Edit className="w-4 h-4" />
                          </button>
                          <button
                            onClick={() => deleteMenuItem(item.id)}
                            className="text-[#EF4444] hover:text-[#DC2626] p-2 hover:bg-[#FEE2E2] rounded-lg transition"
                            title="Delete"
                          >
                            <Trash2 className="w-4 h-4" />
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            {/* Empty State */}
            {filteredItems.length === 0 && (
              <div className="p-12 text-center">
                <div className="max-w-md mx-auto">
                  <p className="text-[#6B7280]">No menu items found</p>
                </div>
              </div>
            )}
          </Card>
        </div>
      </div>

      {/* Add/Edit Modal */}
      <Dialog open={isModalOpen} onOpenChange={setIsModalOpen}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>{editingItem ? 'Edit Menu Item' : 'Add Menu Item'}</DialogTitle>
          </DialogHeader>
          <div className="grid gap-4 py-4">
            <div className="grid gap-2">
              <Input
                label="Item Name"
                name="name"
                value={formData.name}
                onChange={handleInputChange}
                placeholder="e.g., Margherita Pizza"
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
                placeholder="Describe the dish..."
              />
            </div>
            <div className="grid grid-cols-2 gap-4">
              <Input
                label="Price ($)"
                name="price"
                type="number"
                step="0.01"
                value={formData.price}
                onChange={handleInputChange}
                placeholder="0.00"
              />
              <Input
                label="Category"
                name="category"
                value={formData.category}
                onChange={handleInputChange}
                placeholder="e.g., Pizza"
              />
            </div>
            <div className="grid gap-2">
              <Input
                label="Image URL"
                name="imageUrl"
                value={formData.imageUrl}
                onChange={handleInputChange}
                placeholder="https://..."
              />
            </div>
            <div className="flex items-center gap-4 mt-2">
              <label className="flex items-center gap-2 cursor-pointer">
                <input
                  type="checkbox"
                  name="isVeg"
                  checked={formData.isVeg}
                  onChange={handleInputChange}
                  className="w-4 h-4 text-[#FF6B35] rounded focus:ring-[#FF6B35]"
                />
                <span className="text-sm font-medium text-[#1F2937]">Vegetarian</span>
              </label>
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setIsModalOpen(false)}>Cancel</Button>
            <Button onClick={handleSubmit} className="bg-[#FF6B35] hover:bg-[#FF5722] text-white">
              {editingItem ? 'Save Changes' : 'Add Item'}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}