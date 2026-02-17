import { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router';
import { Search, SlidersHorizontal, Star, Clock, DollarSign, X, ShoppingCart, LogOut, User } from 'lucide-react';
import { Card } from '../components/Card';
import { Button } from '../components/Button';
import { Badge } from '../components/Badge';
import { LoadingSkeleton } from '../components/LoadingSkeleton';
import restaurantService from '../services/restaurantService';
import { sessionAPI, cartAPI } from '../utils/api';

export function RestaurantList() {
  const navigate = useNavigate();
  const [restaurants, setRestaurants] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchQuery, setSearchQuery] = useState('');
  const [showFilters, setShowFilters] = useState(false);
  const [cart, setCart] = useState(cartAPI.getCart());
  const [user, setUser] = useState(sessionAPI.getCurrentUser());
  const [filters, setFilters] = useState({
    cuisineType: [],
    minRating: 0,
    maxDeliveryTime: 60,
    onlyOpen: false,
    sortBy: 'rating'
  });

  const cuisineTypes = ['Italian', 'American', 'Japanese', 'Mexican', 'Thai'];

  useEffect(() => {
    loadRestaurants();
  }, [filters]);

  const loadRestaurants = async () => {
    setLoading(true);
    try {
      const data = await restaurantService.getAll();
      // Transform backend data to match frontend expectations
      const transformedData = data.map(restaurant => ({
        ...restaurant,
        isOpen: restaurant.status === 'OPEN',
        imageUrl: restaurant.imageUrl || `https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=400&q=80`
      }));
      setRestaurants(transformedData);
    } catch (error) {
      console.error('Error loading restaurants:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleCuisineToggle = (cuisine) => {
    const newCuisines = filters.cuisineType.includes(cuisine)
      ? filters.cuisineType.filter(c => c !== cuisine)
      : [...filters.cuisineType, cuisine];
    setFilters({ ...filters, cuisineType: newCuisines });
  };

  const clearFilters = () => {
    setFilters({
      cuisineType: [],
      minRating: 0,
      maxDeliveryTime: 60,
      onlyOpen: false,
      sortBy: 'rating'
    });
  };

  const filteredRestaurants = restaurants.filter(restaurant =>
    restaurant.name.toLowerCase().includes(searchQuery.toLowerCase()) ||
    restaurant.cuisineType.toLowerCase().includes(searchQuery.toLowerCase())
  );

  const featuredRestaurants = restaurants.filter(r => r.rating >= 4.5 && r.status === 'OPEN').slice(0, 5);

  const handleLogout = () => {
    sessionAPI.clearSession();
    navigate('/login');
  };

  const totalItems = cart.items.reduce((sum, item) => sum + item.quantity, 0);

  return (
    <div className="min-h-screen bg-[#F9FAFB]">
      {/* Top Navigation */}
      <nav className="bg-white shadow-md sticky top-0 z-50">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between items-center h-16">
            <div className="flex items-center">
              <h1 className="text-2xl font-bold text-[#FF6B35]">FoodExpress</h1>
            </div>
            
            <div className="flex items-center gap-4">
              <Link to="/orders/history" className="text-[#1F2937] hover:text-[#FF6B35] transition-colors">
                My Orders
              </Link>
              <Link to="/checkout" className="relative">
                <Button variant="outline" className="flex items-center gap-2">
                  <ShoppingCart size={20} />
                  Cart
                  {totalItems > 0 && (
                    <span className="absolute -top-2 -right-2 bg-[#FF6B35] text-white text-xs rounded-full w-5 h-5 flex items-center justify-center">
                      {totalItems}
                    </span>
                  )}
                </Button>
              </Link>
              <div className="relative group">
                <Button variant="ghost" className="flex items-center gap-2">
                  <User size={20} />
                  {user?.name}
                </Button>
                <div className="absolute right-0 mt-2 w-48 bg-white rounded-lg shadow-lg py-2 opacity-0 invisible group-hover:opacity-100 group-hover:visible transition-all">
                  <button
                    onClick={handleLogout}
                    className="w-full text-left px-4 py-2 text-sm text-[#1F2937] hover:bg-gray-100 flex items-center gap-2"
                  >
                    <LogOut size={16} />
                    Logout
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </nav>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Search Bar */}
        <div className="mb-8">
          <div className="flex gap-4">
            <div className="flex-1 relative">
              <Search className="absolute left-4 top-1/2 transform -translate-y-1/2 text-gray-400" size={20} />
              <input
                type="text"
                placeholder="Search restaurants or cuisines..."
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                className="w-full pl-12 pr-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-[#FF6B35] focus:border-transparent outline-none"
              />
            </div>
            <Button
              variant="outline"
              className="flex items-center gap-2"
              onClick={() => setShowFilters(!showFilters)}
            >
              <SlidersHorizontal size={20} />
              Filters
            </Button>
          </div>
        </div>

        <div className="flex gap-8">
          {/* Filters Sidebar */}
          <div className={`${showFilters ? 'block' : 'hidden'} lg:block w-64 flex-shrink-0`}>
            <Card className="sticky top-24">
              <div className="p-6 space-y-6">
                <div className="flex justify-between items-center">
                  <h3 className="font-bold text-[#1F2937]">Filters</h3>
                  <button onClick={clearFilters} className="text-sm text-[#FF6B35] hover:underline">
                    Clear All
                  </button>
                </div>

                {/* Cuisine Type */}
                <div>
                  <h4 className="font-medium text-[#1F2937] mb-3">Cuisine Type</h4>
                  <div className="space-y-2">
                    {cuisineTypes.map(cuisine => (
                      <label key={cuisine} className="flex items-center">
                        <input
                          type="checkbox"
                          checked={filters.cuisineType.includes(cuisine)}
                          onChange={() => handleCuisineToggle(cuisine)}
                          className="w-4 h-4 text-[#FF6B35] border-gray-300 rounded focus:ring-[#FF6B35]"
                        />
                        <span className="ml-2 text-sm text-[#1F2937]">{cuisine}</span>
                      </label>
                    ))}
                  </div>
                </div>

                {/* Rating */}
                <div>
                  <h4 className="font-medium text-[#1F2937] mb-3">Minimum Rating</h4>
                  <input
                    type="range"
                    min="0"
                    max="5"
                    step="0.5"
                    value={filters.minRating}
                    onChange={(e) => setFilters({ ...filters, minRating: parseFloat(e.target.value) })}
                    className="w-full"
                  />
                  <div className="flex justify-between text-sm text-[#6B7280]">
                    <span>0</span>
                    <span className="font-medium text-[#FF6B35]">{filters.minRating}+</span>
                    <span>5</span>
                  </div>
                </div>

                {/* Delivery Time */}
                <div>
                  <h4 className="font-medium text-[#1F2937] mb-3">Max Delivery Time</h4>
                  <input
                    type="range"
                    min="15"
                    max="60"
                    step="5"
                    value={filters.maxDeliveryTime}
                    onChange={(e) => setFilters({ ...filters, maxDeliveryTime: parseInt(e.target.value) })}
                    className="w-full"
                  />
                  <div className="flex justify-between text-sm text-[#6B7280]">
                    <span>15 min</span>
                    <span className="font-medium text-[#FF6B35]">{filters.maxDeliveryTime} min</span>
                    <span>60 min</span>
                  </div>
                </div>

                {/* Only Open */}
                <label className="flex items-center">
                  <input
                    type="checkbox"
                    checked={filters.onlyOpen}
                    onChange={(e) => setFilters({ ...filters, onlyOpen: e.target.checked })}
                    className="w-4 h-4 text-[#FF6B35] border-gray-300 rounded focus:ring-[#FF6B35]"
                  />
                  <span className="ml-2 text-sm text-[#1F2937]">Only Open Restaurants</span>
                </label>
              </div>
            </Card>
          </div>

          {/* Main Content */}
          <div className="flex-1">
            {/* Featured Restaurants */}
            {featuredRestaurants.length > 0 && (
              <div className="mb-8">
                <h2 className="text-xl font-bold text-[#1F2937] mb-4">Featured Restaurants</h2>
                <div className="flex gap-4 overflow-x-auto pb-4 hide-scrollbar">
                  {featuredRestaurants.map(restaurant => (
                    <Link
                      key={restaurant.id}
                      to={`/restaurants/${restaurant.id}`}
                      className="flex-shrink-0 w-64"
                    >
                      <Card hover className="h-full">
                        <img
                          src={restaurant.imageUrl}
                          alt={restaurant.name}
                          className="w-full h-40 object-cover"
                        />
                        <div className="p-4">
                          <h3 className="font-bold text-[#1F2937] mb-1">{restaurant.name}</h3>
                          <p className="text-sm text-[#6B7280] mb-2">{restaurant.cuisineType}</p>
                          <div className="flex items-center gap-2">
                            <div className="flex items-center gap-1">
                              <Star size={16} className="text-[#F59E0B] fill-current" />
                              <span className="text-sm font-medium">{restaurant.rating}</span>
                            </div>
                            <span className="text-gray-300">•</span>
                            <div className="flex items-center gap-1">
                              <Clock size={16} className="text-[#6B7280]" />
                              <span className="text-sm">{restaurant.deliveryTime} min</span>
                            </div>
                          </div>
                        </div>
                      </Card>
                    </Link>
                  ))}
                </div>
              </div>
            )}

            {/* All Restaurants */}
            <div className="flex justify-between items-center mb-4">
              <h2 className="text-xl font-bold text-[#1F2937]">
                {filteredRestaurants.length} restaurants found
              </h2>
              <select
                value={filters.sortBy}
                onChange={(e) => setFilters({ ...filters, sortBy: e.target.value })}
                className="px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-[#FF6B35] focus:border-transparent outline-none"
              >
                <option value="rating">Sort by Rating</option>
                <option value="deliveryTime">Sort by Delivery Time</option>
              </select>
            </div>

            {loading ? (
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                {[...Array(6)].map((_, i) => (
                  <LoadingSkeleton key={i} type="card" />
                ))}
              </div>
            ) : (
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                {filteredRestaurants.map(restaurant => (
                  <Link key={restaurant.id} to={`/restaurants/${restaurant.id}`}>
                    <Card hover className="h-full">
                      <div className="relative">
                        <img
                          src={restaurant.imageUrl}
                          alt={restaurant.name}
                          className="w-full h-48 object-cover"
                        />
                        {restaurant.status === 'CLOSED' && (
                          <div className="absolute top-2 right-2">
                            <Badge variant="error">CLOSED</Badge>
                          </div>
                        )}
                      </div>
                      <div className="p-4">
                        <h3 className="font-bold text-[#1F2937] mb-1">{restaurant.name}</h3>
                        <p className="text-sm text-[#6B7280] mb-3">{restaurant.cuisineType}</p>
                        <div className="flex items-center justify-between">
                          <div className="flex items-center gap-1">
                            <Star size={16} className="text-[#F59E0B] fill-current" />
                            <span className="text-sm font-medium">{restaurant.rating}</span>
                          </div>
                          <div className="flex items-center gap-1 text-[#6B7280]">
                            <Clock size={16} />
                            <span className="text-sm">{restaurant.deliveryTime} min</span>
                          </div>
                          <div className="flex items-center gap-1 text-[#6B7280]">
                            <DollarSign size={16} />
                            <span className="text-sm">${restaurant.deliveryFee}</span>
                          </div>
                        </div>
                      </div>
                    </Card>
                  </Link>
                ))}
              </div>
            )}

            {!loading && filteredRestaurants.length === 0 && (
              <div className="text-center py-12">
                <p className="text-[#6B7280] mb-4">No restaurants found matching your criteria</p>
                <Button onClick={clearFilters}>Clear Filters</Button>
              </div>
            )}
          </div>
        </div>
      </div>

      <style>{`
        .hide-scrollbar::-webkit-scrollbar {
          display: none;
        }
        .hide-scrollbar {
          -ms-overflow-style: none;
          scrollbar-width: none;
        }
      `}</style>
    </div>
  );
}
