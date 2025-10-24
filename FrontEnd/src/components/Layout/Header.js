import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import Button from '../UI/Button';
import NotificationBell from '../UI/NotificationBell';

const Header = ({ onMobileMenuToggle }) => {
  const { isAuthenticated, user, logout, role } = useAuth();
  const navigate = useNavigate();

  // Debug logging - uncomment for debugging:
  // console.log('Header - isAuthenticated:', isAuthenticated);
  // console.log('Header - user:', user);
  // console.log('Header - role:', role);

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  return (
    <header className="bg-white shadow-sm border-b border-gray-200 sticky top-0 z-50">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        {/* Main Header Row */}
        <div className="flex justify-between items-center h-12">
          {/* Logo */}
          <Link to="/" className="flex items-center flex-shrink-0">
            <div className="flex-shrink-0">
              <h1 className="text-xl sm:text-2xl font-bold text-primary-600">
                Welcome Mobile City
              </h1>
            </div>
          </Link>

          {/* Desktop Navigation - Only show on very large screens */}
          <nav className="hidden xxl:flex space-x-6">
            <Link 
              to="/" 
              className="text-gray-700 hover:text-primary-600 px-3 py-2 text-sm font-medium transition-colors"
            >
              Home
            </Link>
            <Link 
              to="/products" 
              className="text-gray-700 hover:text-primary-600 px-3 py-2 text-sm font-medium transition-colors"
            >
              Products
            </Link>
            {isAuthenticated && (role === 'user' || user?.role?.toLowerCase() === 'user') && (
              <>
                <Link 
                  to="/user/request-product" 
                  className="text-gray-700 hover:text-primary-600 px-3 py-2 text-sm font-medium transition-colors"
                >
                  Request Product
                </Link>
                <Link 
                  to="/user/advance-booking" 
                  className="text-gray-700 hover:text-primary-600 px-3 py-2 text-sm font-medium transition-colors"
                >
                  Advance Booking
                </Link>
                <Link 
                  to="/user/notifications" 
                  className="text-gray-700 hover:text-primary-600 px-3 py-2 text-sm font-medium transition-colors"
                >
                  Notifications
                </Link>
              </>
            )}
            {isAuthenticated && (role === 'admin' || user?.role?.toLowerCase() === 'admin') && (
              <>
                <Link 
                  to="/admin/products" 
                  className="text-gray-700 hover:text-primary-600 px-3 py-2 text-sm font-medium transition-colors"
                >
                  Manage Products
                </Link>
                <Link 
                  to="/admin/categories" 
                  className="text-gray-700 hover:text-primary-600 px-3 py-2 text-sm font-medium transition-colors"
                >
                  Categories
                </Link>
                <Link 
                  to="/admin/requests" 
                  className="text-gray-700 hover:text-primary-600 px-3 py-2 text-sm font-medium transition-colors"
                >
                  Requests
                </Link>
                <Link 
                  to="/admin/bookings" 
                  className="text-gray-700 hover:text-primary-600 px-3 py-2 text-sm font-medium transition-colors"
                >
                  Bookings
                </Link>
                <Link 
                  to="/admin/repairs" 
                  className="text-gray-700 hover:text-primary-600 px-3 py-2 text-sm font-medium transition-colors"
                >
                  Repairs
                </Link>
                <Link 
                  to="/admin/notifications" 
                  className="text-gray-700 hover:text-primary-600 px-3 py-2 text-sm font-medium transition-colors"
                >
                  Notifications
                </Link>
              </>
            )}
          </nav>

          {/* User Actions - Desktop */}
          <div className="hidden md:flex items-center space-x-3">
            {isAuthenticated ? (
              <div className="flex items-center space-x-3">
                <span className="text-sm text-gray-700 hidden lg:block">
                  Welcome, {user?.name}
                </span>
                <NotificationBell />
                <Link to={(role === 'admin' || user?.role?.toLowerCase() === 'admin') ? '/admin/dashboard' : '/user/dashboard'}>
                  <Button variant="outline" size="small">
                    Dashboard
                  </Button>
                </Link>
                <Button variant="secondary" size="small" onClick={handleLogout}>
                  Logout
                </Button>
              </div>
            ) : (
              <div className="flex items-center space-x-2">
                <Link to="/login">
                  <Button variant="outline" size="small">
                    Login
                  </Button>
                </Link>
                <Link to="/register">
                  <Button size="small">
                    Register
                  </Button>
                </Link>
              </div>
            )}
          </div>

          {/* Mobile menu button and notification bell */}
          <div className="md:hidden flex items-center space-x-2">
            {isAuthenticated && <NotificationBell />}
            <button
              onClick={onMobileMenuToggle}
              className="text-gray-700 hover:text-primary-600 focus:outline-none focus:text-primary-600 p-2"
            >
              <svg className="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M4 6h16M4 12h16M4 18h16" />
              </svg>
            </button>
          </div>
        </div>

        {/* Secondary Navigation Row - For tablets and medium screens */}
        <div className="hidden md:block xxl:block border-t border-gray-100 h-10">
          <nav className="flex justify-center space-x-6 py-1 ">
            <Link 
              to="/" 
              className="text-gray-700 hover:text-primary-600 px-3 py-2 text-sm font-medium transition-colors"
            >
              Home
            </Link>
            <Link 
              to="/products" 
              className="text-gray-700 hover:text-primary-600 px-3 py-2 text-sm font-medium transition-colors"
            >
              Products
            </Link>
            {isAuthenticated && (role === 'user' || user?.role?.toLowerCase() === 'user') && (
              <>
                <Link 
                  to="/user/request-product" 
                  className="text-gray-700 hover:text-primary-600 px-3 py-2 text-sm font-medium transition-colors"
                >
                  Request Product
                </Link>
                <Link 
                  to="/user/advance-booking" 
                  className="text-gray-700 hover:text-primary-600 px-3 py-2 text-sm font-medium transition-colors"
                >
                  Advance Booking
                </Link>
                <Link 
                  to="/user/notifications" 
                  className="text-gray-700 hover:text-primary-600 px-3 py-2 text-sm font-medium transition-colors"
                >
                  Notifications
                </Link>
              </>
            )}
            {isAuthenticated && (role === 'admin' || user?.role?.toLowerCase() === 'admin') && (
              <>
                <Link 
                  to="/admin/products" 
                  className="text-gray-700 hover:text-primary-600 px-3 py-2 text-sm font-medium transition-colors"
                >
                  Manage Products
                </Link>
                <Link 
                  to="/admin/categories" 
                  className="text-gray-700 hover:text-primary-600 px-3 py-2 text-sm font-medium transition-colors"
                >
                  Categories
                </Link>
                <Link 
                  to="/admin/requests" 
                  className="text-gray-700 hover:text-primary-600 px-3 py-2 text-sm font-medium transition-colors"
                >
                  Requests
                </Link>
                <Link 
                  to="/admin/bookings" 
                  className="text-gray-700 hover:text-primary-600 px-3 py-2 text-sm font-medium transition-colors"
                >
                  Bookings
                </Link>
                <Link 
                  to="/admin/repairs" 
                  className="text-gray-700 hover:text-primary-600 px-3 py-2 text-sm font-medium transition-colors"
                >
                  Repairs
                </Link>
                <Link 
                  to="/admin/notifications" 
                  className="text-gray-700 hover:text-primary-600 px-3 py-2 text-sm font-medium transition-colors"
                >
                  Notifications
                </Link>
              </>
            )}
          </nav>
        </div>
      </div>
    </header>
  );
};

export default Header;
