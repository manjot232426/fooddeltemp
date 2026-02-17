import { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router';
import { ArrowLeft, Star, Clock, DollarSign, Plus, Minus, ShoppingCart, Leaf } from 'lucide-react';
import { Card } from '../components/Card';
import { Button } from '../components/Button';
import { Badge } from '../components/Badge';
import { LoadingSkeleton } from '../components/LoadingSkeleton';
import restaurantService from '../services/restaurantService';
import { cartAPI } from '../utils/api';
import { toast } from 'sonner';

export function RestaurantDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [restaurant, setRestaurant] = useState(null);
  const [menuItems, setMenuItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedCategory, setSelectedCategory] = useState('All');
  const [cart, setCart] = useState(cartAPI.getCart());

  useEffect(() => {
    loadRestaurantData();
  }, [id]);

  const loadRestaurantData = async () => {
    setLoading(true);
    try {
      const [restaurantData, menuData] = await Promise.all([
        restaurantService.getById(id),
        restaurantService.getMenu(id)
      ]);
      // Transform backend data
      const transformedRestaurant = {
        ...restaurantData,
        isOpen: restaurantData.status === 'OPEN',
        imageUrl: restaurantData.imageUrl || `https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=800&q=80`
      };
      const transformedMenu = menuData.map(item => ({
        ...item,
        imageUrl: item.imageUrl || `https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=400&q=80`
      }));
      setRestaurant(transformedRestaurant);
      setMenuItems(transformedMenu);
    } catch (error) {
      console.error('Error loading restaurant:', error);
      toast.error('Failed to load restaurant data');
    } finally {
      setLoading(false);
    }
  };

  const categories = ['All', ...new Set(menuItems.map(item => item.category))];
  
  const filteredItems = selectedCategory === 'All'
    ? menuItems
    : menuItems.filter(item => item.category === selectedCategory);

  const getItemQuantity = (menuItemId) => {
    const item = cart.items.find(i => i.menuItemId === menuItemId);
    return item ? item.quantity : 0;
  };

  const handleAddToCart = (item) => {
    if (restaurant.status === 'CLOSED') {
      toast.error('Restaurant is currently closed');
      return;
    }

    if (!item.available) {
      toast.error('This item is currently unavailable');
      return;
    }

    const updatedCart = cartAPI.addToCart(parseInt(id), {
      menuItemId: item.id,
      name: item.name,
      price: item.price,
      restaurantName: restaurant.name
    });
    setCart(updatedCart);
    toast.success('Added to cart!');
  };

  const handleUpdateQuantity = (menuItemId, change) => {
    const currentQuantity = getItemQuantity(menuItemId);
    const newQuantity = currentQuantity + change;
    const updatedCart = cartAPI.updateQuantity(menuItemId, newQuantity);
    setCart(updatedCart);
    
    if (newQuantity === 0) {
      toast.success('Removed from cart');
    }
  };

  const totalItems = cart.items.reduce((sum, item) => sum + item.quantity, 0);

  if (loading) {
    return (
      <div className="min-h-screen bg-[#F9FAFB]">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
          <LoadingSkeleton type="text" />
        </div>
      </div>
    );
  }

  if (!restaurant) {
    return (
      <div className="min-h-screen bg-[#F9FAFB] flex items-center justify-center">
        <div className="text-center">
          <p className="text-[#6B7280] mb-4">Restaurant not found</p>
          <Button onClick={() => navigate('/restaurants')}>Back to Restaurants</Button>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-[#F9FAFB]">
      {/* Header */}
      <div className="bg-white shadow-md sticky top-0 z-50">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between items-center h-16">
            <button
              onClick={() => navigate('/restaurants')}
              className="flex items-center gap-2 text-[#1F2937] hover:text-[#FF6B35] transition-colors"
            >
              <ArrowLeft size={20} />
              Back
            </button>
            
            <h1 className="text-2xl font-bold text-[#FF6B35]">FoodExpress</h1>
            
            <Link to="/checkout">
              <Button variant="primary" className="flex items-center gap-2">
                <ShoppingCart size={20} />
                Cart ({totalItems})
              </Button>
            </Link>
          </div>
        </div>
      </div>

      {/* Restaurant Hero */}
      <div className="relative h-80 overflow-hidden">
        <img
          src={restaurant.imageUrl}
          alt={restaurant.name}
          className="w-full h-full object-cover"
        />
        <div className="absolute inset-0 bg-gradient-to-t from-black/60 to-transparent" />
        <div className="absolute bottom-0 left-0 right-0 text-white p-8">
          <div className="max-w-7xl mx-auto">
            <div className="flex items-center gap-3 mb-2">
              <h1 className="text-4xl font-bold">{restaurant.name}</h1>
              <Badge variant={restaurant.status === 'OPEN' ? 'success' : 'error'}>
                {restaurant.status}
              </Badge>
            </div>
            <p className="text-lg opacity-90 mb-4">{restaurant.description}</p>
            <div className="flex items-center gap-6">
              <div className="flex items-center gap-2">
                <Star size={20} className="text-[#F59E0B] fill-current" />
                <span className="font-medium">{restaurant.rating}</span>
              </div>
              <div className="flex items-center gap-2">
                <Clock size={20} />
                <span>{restaurant.deliveryTime} min</span>
              </div>
              <div className="flex items-center gap-2">
                <DollarSign size={20} />
                <span>${restaurant.deliveryFee} delivery</span>
              </div>
              <div className="text-sm opacity-75">
                {restaurant.cuisineType} Cuisine
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Menu Section */}
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Category Filter */}
        <div className="mb-8">
          <div className="flex gap-3 overflow-x-auto pb-2 hide-scrollbar">
            {categories.map(category => (
              <button
                key={category}
                onClick={() => setSelectedCategory(category)}
                className={`px-4 py-2 rounded-full whitespace-nowrap transition-all ${
                  selectedCategory === category
                    ? 'bg-[#FF6B35] text-white'
                    : 'bg-white text-[#1F2937] hover:bg-gray-100'
                }`}
              >
                {category}
              </button>
            ))}
          </div>
        </div>

        {/* Menu Items Grid */}
        {menuItems.length === 0 ? (
          <div className="text-center py-12">
            <p className="text-[#6B7280]">No menu items available</p>
          </div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            {filteredItems.map(item => {
              const quantity = getItemQuantity(item.id);
              
              return (
                <Card key={item.id} className="overflow-hidden">
                  <div className="flex gap-4 p-4">
                    <div className="flex-1">
                      <div className="flex items-start justify-between mb-2">
                        <div>
                          <h3 className="font-bold text-[#1F2937] mb-1">{item.name}</h3>
                          {item.isVeg && (
                            <div className="inline-flex items-center gap-1 text-[#10B981] text-xs">
                              <Leaf size={14} />
                              <span>Vegetarian</span>
                            </div>
                          )}
                        </div>
                      </div>
                      <p className="text-sm text-[#6B7280] mb-3 line-clamp-2">
                        {item.description}
                      </p>
                      <p className="text-lg font-bold text-[#FF6B35] mb-3">
                        ${item.price.toFixed(2)}
                      </p>
                      
                      {quantity === 0 ? (
                        <Button
                          size="sm"
                          onClick={() => handleAddToCart(item)}
                          disabled={!item.available || restaurant.status === 'CLOSED'}
                          className="w-full"
                        >
                          {item.available ? 'Add to Cart' : 'Unavailable'}
                        </Button>
                      ) : (
                        <div className="flex items-center gap-2">
                          <Button
                            size="sm"
                            variant="outline"
                            onClick={() => handleUpdateQuantity(item.id, -1)}
                            className="px-2"
                          >
                            <Minus size={16} />
                          </Button>
                          <span className="font-medium min-w-[2rem] text-center">{quantity}</span>
                          <Button
                            size="sm"
                            onClick={() => handleUpdateQuantity(item.id, 1)}
                            className="px-2"
                          >
                            <Plus size={16} />
                          </Button>
                        </div>
                      )}
                    </div>
                    
                    <img
                      src={item.imageUrl}
                      alt={item.name}
                      className="w-28 h-28 object-cover rounded-lg flex-shrink-0"
                    />
                  </div>
                </Card>
              );
            })}
          </div>
        )}
      </div>

      {/* Floating Cart Button */}
      {totalItems > 0 && (
        <div className="fixed bottom-8 right-8 z-40">
          <Link to="/checkout">
            <Button size="lg" className="shadow-2xl flex items-center gap-3">
              <ShoppingCart size={24} />
              <div className="text-left">
                <div className="text-sm opacity-90">{totalItems} items</div>
                <div className="font-bold">View Cart</div>
              </div>
            </Button>
          </Link>
        </div>
      )}

      <style>{`
        .hide-scrollbar::-webkit-scrollbar {
          display: none;
        }
        .hide-scrollbar {
          -ms-overflow-style: none;
          scrollbar-width: none;
        }
        .line-clamp-2 {
          display: -webkit-box;
          -webkit-line-clamp: 2;
          -webkit-box-orient: vertical;
          overflow: hidden;
        }
      `}</style>
    </div>
  );
}
