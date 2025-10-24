import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { useAuth } from './context/AuthContext';
import { NotificationProvider } from './context/NotificationContext';
import Layout from './components/Layout/Layout';
import LoadingSpinner from './components/UI/LoadingSpinner';

// Public Pages
import Home from './pages/Home';
import Products from './pages/Products';
import ProductDetail from './pages/ProductDetail';
import Login from './pages/Auth/Login';
import Register from './pages/Auth/Register';

// Protected Pages
import UserDashboard from './pages/User/Dashboard';
import UserProfile from './pages/User/Profile';
import UserNotifications from './pages/User/Notifications';
import ProductRequest from './pages/User/ProductRequest';
import AdvanceBooking from './pages/User/AdvanceBooking';
import RepairTracking from './pages/User/RepairTracking';

// Admin Pages
import AdminDashboard from './pages/Admin/Dashboard';
import AdminProducts from './pages/Admin/Products';
import AdminCategories from './pages/Admin/Categories';
import AdminRequests from './pages/Admin/Requests';
import AdminBookings from './pages/Admin/Bookings';
import AdminRepairs from './pages/Admin/Repairs';
import AdminNotifications from './pages/Admin/Notifications';

// Protected Route Component
const ProtectedRoute = ({ children, requiredRole = null }) => {
  const { isAuthenticated, role, loading } = useAuth();

  if (loading) {
    return <LoadingSpinner />;
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  if (requiredRole && role !== requiredRole) {
    return <Navigate to="/" replace />;
  }

  return children;
};

// Public Route Component (redirect if authenticated)
const PublicRoute = ({ children }) => {
  const { isAuthenticated, role, loading } = useAuth();

  if (loading) {
    return <LoadingSpinner />;
  }

  if (isAuthenticated) {
    return <Navigate to={role === 'admin' ? '/admin/dashboard' : '/user/dashboard'} replace />;
  }

  return children;
};

function App() {
  const { loading } = useAuth();

  if (loading) {
    return <LoadingSpinner />;
  }

  return (
    <Router>
      <NotificationProvider>
        <div className="App">
          <Routes>
          {/* Public Routes */}
          <Route path="/" element={<Layout><Home /></Layout>} />
          <Route path="/products" element={<Layout><Products /></Layout>} />
          <Route path="/products/:id" element={<Layout><ProductDetail /></Layout>} />
          
          <Route 
            path="/login" 
            element={
              <PublicRoute>
                <Login />
              </PublicRoute>
            } 
          />
          <Route 
            path="/register" 
            element={
              <PublicRoute>
                <Register />
              </PublicRoute>
            } 
          />

          {/* User Protected Routes */}
          <Route 
            path="/user/dashboard" 
            element={
              <ProtectedRoute requiredRole="user">
                <Layout><UserDashboard /></Layout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/user/profile" 
            element={
              <ProtectedRoute requiredRole="user">
                <Layout><UserProfile /></Layout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/user/request-product" 
            element={
              <ProtectedRoute requiredRole="user">
                <Layout><ProductRequest /></Layout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/user/advance-booking" 
            element={
              <ProtectedRoute requiredRole="user">
                <Layout><AdvanceBooking /></Layout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/user/repair-tracking" 
            element={
              <ProtectedRoute requiredRole="user">
                <Layout><RepairTracking /></Layout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/user/notifications" 
            element={
              <ProtectedRoute requiredRole="user">
                <Layout><UserNotifications /></Layout>
              </ProtectedRoute>
            } 
          />

          {/* Admin Protected Routes */}
          <Route 
            path="/admin/dashboard" 
            element={
              <ProtectedRoute requiredRole="admin">
                <Layout><AdminDashboard /></Layout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/admin/products" 
            element={
              <ProtectedRoute requiredRole="admin">
                <Layout><AdminProducts /></Layout>
              </ProtectedRoute>
            }
          />
          <Route 
            path="/admin/categories" 
            element={
              <ProtectedRoute requiredRole="admin">
                <Layout><AdminCategories /></Layout>
              </ProtectedRoute>
            }
          />
          <Route 
            path="/admin/requests" 
            element={
              <ProtectedRoute requiredRole="admin">
                <Layout><AdminRequests /></Layout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/admin/bookings" 
            element={
              <ProtectedRoute requiredRole="admin">
                <Layout><AdminBookings /></Layout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/admin/repairs" 
            element={
              <ProtectedRoute requiredRole="admin">
                <Layout><AdminRepairs /></Layout>
              </ProtectedRoute>
            } 
          />
          <Route 
            path="/admin/notifications" 
            element={
              <ProtectedRoute requiredRole="admin">
                <Layout><AdminNotifications /></Layout>
              </ProtectedRoute>
            } 
          />

          {/* Catch all route */}
          <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </div>
      </NotificationProvider>
    </Router>
  );
}

export default App;
