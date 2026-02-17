import { createBrowserRouter, Navigate } from 'react-router';
import { Welcome } from './pages/Welcome';
import { Login } from './pages/Login';
import { Register } from './pages/Register';
import { RestaurantList } from './pages/RestaurantList';
import { RestaurantDetail } from './pages/RestaurantDetail';
import { Checkout } from './pages/Checkout';
import { OrderTracking } from './pages/OrderTracking';
import { OrderHistory } from './pages/OrderHistory';
import { NotImplemented } from './pages/NotImplemented';

// Owner pages
import { OwnerDashboard } from './pages/owner/OwnerDashboard';
import { OwnerRestaurants } from './pages/owner/OwnerRestaurants';
import { OwnerMenu } from './pages/owner/OwnerMenu';
import { OwnerOrders } from './pages/owner/OwnerOrders';
import { OwnerAnalytics } from './pages/owner/OwnerAnalytics';

// Agent pages
import { AgentDashboard } from './pages/agent/AgentDashboard';
import { AgentQueue } from './pages/agent/AgentQueue';
import { AgentActive } from './pages/agent/AgentActive';
import { AgentHistory } from './pages/agent/AgentHistory';
import { AgentEarnings } from './pages/agent/AgentEarnings';

// Admin pages
import { AdminDashboard } from './pages/admin/AdminDashboard';
import { AdminUsers } from './pages/admin/AdminUsers';
import { AdminRestaurants } from './pages/admin/AdminRestaurants';
import { AdminOrders } from './pages/admin/AdminOrders';
import { AdminCampaigns } from './pages/admin/AdminCampaigns';
import { AdminTemplates } from './pages/admin/AdminTemplates';

// Protected route wrapper
function ProtectedRoute({ children }) {
  const user = JSON.parse(localStorage.getItem('currentUser') || 'null');

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  return children;
}

export const router = createBrowserRouter([
  {
    path: '/',
    element: <Welcome />
  },
  {
    path: '/login',
    element: <Login />
  },
  {
    path: '/register',
    element: <Register />
  },
  {
    path: '/restaurants',
    element: (
      <ProtectedRoute>
        <RestaurantList />
      </ProtectedRoute>
    )
  },
  {
    path: '/restaurants/:id',
    element: (
      <ProtectedRoute>
        <RestaurantDetail />
      </ProtectedRoute>
    )
  },
  {
    path: '/checkout',
    element: (
      <ProtectedRoute>
        <Checkout />
      </ProtectedRoute>
    )
  },
  {
    path: '/orders/:id/track',
    element: (
      <ProtectedRoute>
        <OrderTracking />
      </ProtectedRoute>
    )
  },
  {
    path: '/orders/history',
    element: (
      <ProtectedRoute>
        <OrderHistory />
      </ProtectedRoute>
    )
  },
  {
    path: '/owner/dashboard',
    element: (
      <ProtectedRoute>
        <OwnerDashboard />
      </ProtectedRoute>
    )
  },
  {
    path: '/owner/restaurants',
    element: (
      <ProtectedRoute>
        <OwnerRestaurants />
      </ProtectedRoute>
    )
  },
  {
    path: '/owner/menu',
    element: (
      <ProtectedRoute>
        <OwnerMenu />
      </ProtectedRoute>
    )
  },
  {
    path: '/owner/orders',
    element: (
      <ProtectedRoute>
        <OwnerOrders />
      </ProtectedRoute>
    )
  },
  {
    path: '/owner/analytics',
    element: (
      <ProtectedRoute>
        <OwnerAnalytics />
      </ProtectedRoute>
    )
  },
  {
    path: '/agent/dashboard',
    element: (
      <ProtectedRoute>
        <AgentDashboard />
      </ProtectedRoute>
    )
  },
  {
    path: '/agent/queue',
    element: (
      <ProtectedRoute>
        <AgentQueue />
      </ProtectedRoute>
    )
  },
  {
    path: '/agent/active',
    element: (
      <ProtectedRoute>
        <AgentActive />
      </ProtectedRoute>
    )
  },
  {
    path: '/agent/history',
    element: (
      <ProtectedRoute>
        <AgentHistory />
      </ProtectedRoute>
    )
  },
  {
    path: '/agent/earnings',
    element: (
      <ProtectedRoute>
        <AgentEarnings />
      </ProtectedRoute>
    )
  },
  {
    path: '/admin/dashboard',
    element: (
      <ProtectedRoute>
        <AdminDashboard />
      </ProtectedRoute>
    )
  },
  {
    path: '/admin/users',
    element: (
      <ProtectedRoute>
        <AdminUsers />
      </ProtectedRoute>
    )
  },
  {
    path: '/admin/restaurants',
    element: (
      <ProtectedRoute>
        <AdminRestaurants />
      </ProtectedRoute>
    )
  },
  {
    path: '/admin/orders',
    element: (
      <ProtectedRoute>
        <AdminOrders />
      </ProtectedRoute>
    )
  },
  {
    path: '/admin/campaigns',
    element: (
      <ProtectedRoute>
        <AdminCampaigns />
      </ProtectedRoute>
    )
  },
  {
    path: '/admin/templates',
    element: (
      <ProtectedRoute>
        <AdminTemplates />
      </ProtectedRoute>
    )
  },
  {
    path: '*',
    element: (
      <div className="min-h-screen bg-[#F9FAFB] flex items-center justify-center">
        <div className="text-center">
          <h1 className="text-6xl font-bold text-[#FF6B35] mb-4">404</h1>
          <p className="text-[#6B7280] mb-6">Page not found</p>
          <a href="/restaurants" className="text-[#FF6B35] hover:underline">
            Back to Home
          </a>
        </div>
      </div>
    )
  }
]);