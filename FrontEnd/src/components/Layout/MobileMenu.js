import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import Button from '../UI/Button';

const MobileMenu = ({ isOpen, onClose }) => {
  const { isAuthenticated, user, logout, role } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/');
    onClose();
  };

  if (!isOpen) return null;

  return (
    <div className="md:hidden">
      <div className="px-2 pt-2 pb-3 space-y-1 sm:px-3 bg-white border-b border-gray-200">
        <Link
          to="/"
          className="text-gray-700 hover:text-primary-600 block px-3 py-2 text-base font-medium"
          onClick={onClose}
        >
          Home
        </Link>
        <Link
          to="/products"
          className="text-gray-700 hover:text-primary-600 block px-3 py-2 text-base font-medium"
          onClick={onClose}
        >
          Products
        </Link>
        
        {isAuthenticated && (role === 'user' || user?.role?.toLowerCase() === 'user') && (
          <>
            <Link
              to="/user/request-product"
              className="text-gray-700 hover:text-primary-600 block px-3 py-2 text-base font-medium"
              onClick={onClose}
            >
              Request Product
            </Link>
            <Link
              to="/user/advance-booking"
              className="text-gray-700 hover:text-primary-600 block px-3 py-2 text-base font-medium"
              onClick={onClose}
            >
              Advance Booking
            </Link>
          </>
        )}

        {isAuthenticated && (role === 'admin' || user?.role?.toLowerCase() === 'admin') && (
          <>
            <Link
              to="/admin/products"
              className="text-gray-700 hover:text-primary-600 block px-3 py-2 text-base font-medium"
              onClick={onClose}
            >
              Manage Products
            </Link>
            <Link
              to="/admin/requests"
              className="text-gray-700 hover:text-primary-600 block px-3 py-2 text-base font-medium"
              onClick={onClose}
            >
              Manage Requests
            </Link>
            <Link
              to="/admin/bookings"
              className="text-gray-700 hover:text-primary-600 block px-3 py-2 text-base font-medium"
              onClick={onClose}
            >
              Manage Bookings
            </Link>
            <Link
              to="/admin/repairs"
              className="text-gray-700 hover:text-primary-600 block px-3 py-2 text-base font-medium"
              onClick={onClose}
            >
              Manage Repairs
            </Link>
            <Link
              to="/admin/notifications"
              className="text-gray-700 hover:text-primary-600 block px-3 py-2 text-base font-medium"
              onClick={onClose}
            >
              Notifications
            </Link>
          </>
        )}

        {isAuthenticated ? (
          <div className="pt-4 pb-3 border-t border-gray-200">
            <div className="px-3 mb-3">
              <div className="text-base font-medium text-gray-800">
                {user?.name}
              </div>
              <div className="text-sm font-medium text-gray-500">
                {user?.email}
              </div>
            </div>
            <div className="px-3 space-y-2">
              <Link
                to={(role === 'admin' || user?.role?.toLowerCase() === 'admin') ? '/admin/dashboard' : '/user/dashboard'}
                className="block px-3 py-2 text-base font-medium text-gray-700 hover:text-primary-600"
                onClick={onClose}
              >
                Dashboard
              </Link>
              <button
                onClick={handleLogout}
                className="block w-full text-left px-3 py-2 text-base font-medium text-gray-700 hover:text-primary-600"
              >
                Logout
              </button>
            </div>
          </div>
        ) : (
          <div className="pt-4 pb-3 border-t border-gray-200">
            <div className="px-3 space-y-2">
              <Link
                to="/login"
                className="block px-3 py-2 text-base font-medium text-gray-700 hover:text-primary-600"
                onClick={onClose}
              >
                Login
              </Link>
              <Link
                to="/register"
                className="block px-3 py-2 text-base font-medium text-gray-700 hover:text-primary-600"
                onClick={onClose}
              >
                Register
              </Link>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default MobileMenu;
