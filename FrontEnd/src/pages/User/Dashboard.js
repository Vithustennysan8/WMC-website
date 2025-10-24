import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { useNotifications } from '../../context/NotificationContext';
import { requestsAPI, bookingsAPI, repairAPI } from '../../services/api';
import Card from '../../components/UI/Card';
import Button from '../../components/UI/Button';
import Badge from '../../components/UI/Badge';
import LoadingSpinner from '../../components/UI/LoadingSpinner';
import { toast } from 'react-toastify';

const UserDashboard = () => {
  const { user } = useAuth();
  const { unreadCount } = useNotifications();
  const [stats, setStats] = useState({
    requests: 0,
    bookings: 0,
    repairs: 0
  });
  const [recentRequests, setRecentRequests] = useState([]);
  const [recentBookings, setRecentBookings] = useState([]);
  const [recentRepairs, setRecentRepairs] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchDashboardData();
  }, []);

  const fetchDashboardData = async () => {
    setLoading(true);
    try {
      const [requestsRes, bookingsRes, repairsRes] = await Promise.all([
        requestsAPI.getUserRequests(),
        bookingsAPI.getUserBookings(),
        repairAPI.getUserRepairs()
      ]);

      setRecentRequests(requestsRes.data.slice(0, 3));
      setRecentBookings(bookingsRes.data.slice(0, 3));
      setRecentRepairs(repairsRes.data.slice(0, 3));

      setStats({
        requests: requestsRes.data.length,
        bookings: bookingsRes.data.length,
        repairs: repairsRes.data.length
      });
    } catch (error) {
      toast.error('Failed to fetch dashboard data');
      console.error('Error fetching dashboard data:', error);
    } finally {
      setLoading(false);
    }
  };

  const getStatusBadge = (status) => {
    const statusConfig = {
      pending: { variant: 'warning', text: 'Pending' },
      approved: { variant: 'success', text: 'Approved' },
      rejected: { variant: 'danger', text: 'Rejected' },
      completed: { variant: 'success', text: 'Completed' },
      'in-progress': { variant: 'info', text: 'In Progress' },
      cancelled: { variant: 'danger', text: 'Cancelled' }
    };

    const config = statusConfig[status] || { variant: 'gray', text: status };
    return <Badge variant={config.variant}>{config.text}</Badge>;
  };

  const formatDate = (dateString) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    });
  };

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <LoadingSpinner size="large" />
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Header */}
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-gray-900 mb-2">
            Welcome back, {user?.name}!
          </h1>
          <p className="text-gray-600">Here's what's happening with your account</p>
        </div>

        {/* Stats Cards */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
          <Card>
            <Card.Body>
              <div className="flex items-center">
                <div className="flex-shrink-0">
                  <div className="w-8 h-8 bg-blue-100 rounded-lg flex items-center justify-center">
                    <span className="text-blue-600 text-lg">📝</span>
                  </div>
                </div>
                <div className="ml-4">
                  <p className="text-sm font-medium text-gray-600">Product Requests</p>
                  <p className="text-2xl font-bold text-gray-900">{stats.requests}</p>
                </div>
              </div>
            </Card.Body>
          </Card>

          <Card>
            <Card.Body>
              <div className="flex items-center">
                <div className="flex-shrink-0">
                  <div className="w-8 h-8 bg-green-100 rounded-lg flex items-center justify-center">
                    <span className="text-green-600 text-lg">📅</span>
                  </div>
                </div>
                <div className="ml-4">
                  <p className="text-sm font-medium text-gray-600">Advance Bookings</p>
                  <p className="text-2xl font-bold text-gray-900">{stats.bookings}</p>
                </div>
              </div>
            </Card.Body>
          </Card>

          <Card>
            <Card.Body>
              <div className="flex items-center">
                <div className="flex-shrink-0">
                  <div className="w-8 h-8 bg-yellow-100 rounded-lg flex items-center justify-center">
                    <span className="text-yellow-600 text-lg">🔧</span>
                  </div>
                </div>
                <div className="ml-4">
                  <p className="text-sm font-medium text-gray-600">Repair Services</p>
                  <p className="text-2xl font-bold text-gray-900">{stats.repairs}</p>
                </div>
              </div>
            </Card.Body>
          </Card>

          <Link to="/user/notifications">
            <Card className="hover:shadow-lg transition-shadow duration-300 cursor-pointer">
              <Card.Body>
                <div className="flex items-center justify-between">
                  <div className="flex items-center">
                    <div className="flex-shrink-0">
                      <div className="w-8 h-8 bg-purple-100 rounded-lg flex items-center justify-center">
                        <span className="text-purple-600 text-lg">🔔</span>
                      </div>
                    </div>
                    <div className="ml-4">
                      <p className="text-sm font-medium text-gray-600">Notifications</p>
                      <p className="text-2xl font-bold text-gray-900">{unreadCount}</p>
                    </div>
                  </div>
                  {unreadCount > 0 && (
                    <Badge variant="danger" size="small">
                      {unreadCount} unread
                    </Badge>
                  )}
                </div>
              </Card.Body>
            </Card>
          </Link>
        </div>

        {/* Quick Actions */}
        <div className="mb-8">
          <h2 className="text-xl font-semibold text-gray-900 mb-4">Quick Actions</h2>
          <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
            <Link to="/user/request-product">
              <Card className="hover:shadow-lg transition-shadow duration-300 cursor-pointer">
                <Card.Body className="text-center">
                  <div className="text-4xl mb-3">📝</div>
                  <h3 className="font-semibold text-gray-900 mb-2">Request Product</h3>
                  <p className="text-sm text-gray-600">Request a product not in stock</p>
                </Card.Body>
              </Card>
            </Link>

            <Link to="/user/advance-booking">
              <Card className="hover:shadow-lg transition-shadow duration-300 cursor-pointer">
                <Card.Body className="text-center">
                  <div className="text-4xl mb-3">📅</div>
                  <h3 className="font-semibold text-gray-900 mb-2">Advance Booking</h3>
                  <p className="text-sm text-gray-600">Book products in advance</p>
                </Card.Body>
              </Card>
            </Link>

            <Link to="/user/repair-tracking">
              <Card className="hover:shadow-lg transition-shadow duration-300 cursor-pointer">
                <Card.Body className="text-center">
                  <div className="text-4xl mb-3">🔧</div>
                  <h3 className="font-semibold text-gray-900 mb-2">Repair Tracking</h3>
                  <p className="text-sm text-gray-600">Track your repair services</p>
                </Card.Body>
              </Card>
            </Link>

            <Link to="/user/notifications">
              <Card className="hover:shadow-lg transition-shadow duration-300 cursor-pointer">
                <Card.Body className="text-center">
                  <div className="text-4xl mb-3">🔔</div>
                  <h3 className="font-semibold text-gray-900 mb-2">Notifications</h3>
                  <p className="text-sm text-gray-600">View all notifications</p>
                  {unreadCount > 0 && (
                    <Badge variant="danger" size="small" className="mt-2">
                      {unreadCount} unread
                    </Badge>
                  )}
                </Card.Body>
              </Card>
            </Link>
          </div>
        </div>

        {/* Recent Activity */}
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          {/* Recent Requests */}
          <Card>
            <Card.Header>
              <div className="flex justify-between items-center">
                <h3 className="text-lg font-semibold text-gray-900">Recent Requests</h3>
                <Link to="/user/request-product">
                  <Button variant="outline" size="small">View All</Button>
                </Link>
              </div>
            </Card.Header>
            <Card.Body>
              {recentRequests.length === 0 ? (
                <p className="text-gray-500 text-center py-4">No requests yet</p>
              ) : (
                <div className="space-y-4">
                  {recentRequests.map((request) => (
                    <div key={request.id} className="border-b border-gray-200 pb-3 last:border-b-0">
                      <div className="flex justify-between items-start mb-1">
                        <h4 className="font-medium text-gray-900 text-sm">{request.productName}</h4>
                        {getStatusBadge(request.status)}
                      </div>
                      <p className="text-xs text-gray-500">{formatDate(request.createdAt)}</p>
                    </div>
                  ))}
                </div>
              )}
            </Card.Body>
          </Card>

          {/* Recent Bookings */}
          <Card>
            <Card.Header>
              <div className="flex justify-between items-center">
                <h3 className="text-lg font-semibold text-gray-900">Recent Bookings</h3>
                <Link to="/user/advance-booking">
                  <Button variant="outline" size="small">View All</Button>
                </Link>
              </div>
            </Card.Header>
            <Card.Body>
              {recentBookings.length === 0 ? (
                <p className="text-gray-500 text-center py-4">No bookings yet</p>
              ) : (
                <div className="space-y-4">
                  {recentBookings.map((booking) => (
                    <div key={booking.id} className="border-b border-gray-200 pb-3 last:border-b-0">
                      <div className="flex justify-between items-start mb-1">
                        <h4 className="font-medium text-gray-900 text-sm">{booking.product}</h4>
                        {getStatusBadge(booking.status)}
                      </div>
                      <p className="text-xs text-gray-500">{formatDate(booking.createdAt)}</p>
                    </div>
                  ))}
                </div>
              )}
            </Card.Body>
          </Card>

          {/* Recent Repairs */}
          <Card>
            <Card.Header>
              <div className="flex justify-between items-center">
                <h3 className="text-lg font-semibold text-gray-900">Recent Repairs</h3>
                <Link to="/user/repair-tracking">
                  <Button variant="outline" size="small">View All</Button>
                </Link>
              </div>
            </Card.Header>
            <Card.Body>
              {recentRepairs.length === 0 ? (
                <p className="text-gray-500 text-center py-4">No repairs yet</p>
              ) : (
                <div className="space-y-4">
                  {recentRepairs.map((repair) => (
                    <div key={repair.id} className="border-b border-gray-200 pb-3 last:border-b-0">
                      <div className="flex justify-between items-start mb-1">
                        <h4 className="font-medium text-gray-900 text-sm">{repair.deviceModel}</h4>
                        {getStatusBadge(repair.status)}
                      </div>
                      <p className="text-xs text-gray-500">{formatDate(repair.createdAt)}</p>
                    </div>
                  ))}
                </div>
              )}
            </Card.Body>
          </Card>
        </div>
      </div>
    </div>
  );
};

export default UserDashboard;
