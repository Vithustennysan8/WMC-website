import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { requestsAPI, bookingsAPI, repairAPI, productsAPI, notificationsAPI } from '../../services/api';
import Card from '../../components/UI/Card';
import Button from '../../components/UI/Button';
import Badge from '../../components/UI/Badge';
import LoadingSpinner from '../../components/UI/LoadingSpinner';
import { toast } from 'react-toastify';

const AdminDashboard = () => {
  const { user } = useAuth();
  const [stats, setStats] = useState({
    totalProducts: 0,
    totalRequests: 0,
    totalBookings: 0,
    totalRepairs: 0,
    pendingRequests: 0,
    pendingBookings: 0,
    pendingRepairs: 0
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
      const [productsRes, requestsRes, bookingsRes, repairsRes] = await Promise.all([
        productsAPI.getAll({ limit: 1 }),
        requestsAPI.getAll({ limit: 5 }),
        bookingsAPI.getAll({ limit: 5 }),
        repairAPI.getAll({ limit: 5 })
      ]);

      const products = productsRes.data.products || [];
      const requests = requestsRes.data || [];
      const bookings = bookingsRes.data || [];
      const repairs = repairsRes.data || [];

      setRecentRequests(requests.slice(0, 3));
      setRecentBookings(bookings.slice(0, 3));
      setRecentRepairs(repairs.slice(0, 3));

      setStats({
        totalProducts: productsRes.data.total || 0,
        totalRequests: requests.length,
        totalBookings: bookings.length,
        totalRepairs: repairs.length,
        pendingRequests: requests.filter(r => r.status === 'pending').length,
        pendingBookings: bookings.filter(b => b.status === 'pending').length,
        pendingRepairs: repairs.filter(r => r.status === 'pending').length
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
      confirmed: { variant: 'success', text: 'Confirmed' },
      cancelled: { variant: 'danger', text: 'Cancelled' },
      completed: { variant: 'success', text: 'Completed' },
      'in-progress': { variant: 'info', text: 'In Progress' }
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
            Admin Dashboard
          </h1>
          <p className="text-gray-600">Welcome back, {user?.name}! Here's your overview</p>
        </div>

        {/* Stats Cards */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
          <Card>
            <Card.Body>
              <div className="flex items-center">
                <div className="flex-shrink-0">
                  <div className="w-8 h-8 bg-blue-100 rounded-lg flex items-center justify-center">
                    <span className="text-blue-600 text-lg">📱</span>
                  </div>
                </div>
                <div className="ml-4">
                  <p className="text-sm font-medium text-gray-600">Total Products</p>
                  <p className="text-2xl font-bold text-gray-900">{stats.totalProducts}</p>
                </div>
              </div>
            </Card.Body>
          </Card>

          <Card>
            <Card.Body>
              <div className="flex items-center">
                <div className="flex-shrink-0">
                  <div className="w-8 h-8 bg-yellow-100 rounded-lg flex items-center justify-center">
                    <span className="text-yellow-600 text-lg">📝</span>
                  </div>
                </div>
                <div className="ml-4">
                  <p className="text-sm font-medium text-gray-600">Pending Requests</p>
                  <p className="text-2xl font-bold text-gray-900">{stats.pendingRequests}</p>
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
                  <p className="text-sm font-medium text-gray-600">Pending Bookings</p>
                  <p className="text-2xl font-bold text-gray-900">{stats.pendingBookings}</p>
                </div>
              </div>
            </Card.Body>
          </Card>

          <Card>
            <Card.Body>
              <div className="flex items-center">
                <div className="flex-shrink-0">
                  <div className="w-8 h-8 bg-purple-100 rounded-lg flex items-center justify-center">
                    <span className="text-purple-600 text-lg">🔧</span>
                  </div>
                </div>
                <div className="ml-4">
                  <p className="text-sm font-medium text-gray-600">Pending Repairs</p>
                  <p className="text-2xl font-bold text-gray-900">{stats.pendingRepairs}</p>
                </div>
              </div>
            </Card.Body>
          </Card>
        </div>

        {/* Quick Actions */}
        <div className="mb-8">
          <h2 className="text-xl font-semibold text-gray-900 mb-4">Quick Actions</h2>
          <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
            <Link to="/admin/products">
              <Card className="hover:shadow-lg transition-shadow duration-300 cursor-pointer">
                <Card.Body className="text-center">
                  <div className="text-4xl mb-3">📱</div>
                  <h3 className="font-semibold text-gray-900 mb-2">Manage Products</h3>
                  <p className="text-sm text-gray-600">Add, edit, or delete products</p>
                </Card.Body>
              </Card>
            </Link>

            <Link to="/admin/requests">
              <Card className="hover:shadow-lg transition-shadow duration-300 cursor-pointer">
                <Card.Body className="text-center">
                  <div className="text-4xl mb-3">📝</div>
                  <h3 className="font-semibold text-gray-900 mb-2">Product Requests</h3>
                  <p className="text-sm text-gray-600">Review and manage requests</p>
                </Card.Body>
              </Card>
            </Link>

            <Link to="/admin/bookings">
              <Card className="hover:shadow-lg transition-shadow duration-300 cursor-pointer">
                <Card.Body className="text-center">
                  <div className="text-4xl mb-3">📅</div>
                  <h3 className="font-semibold text-gray-900 mb-2">Advance Bookings</h3>
                  <p className="text-sm text-gray-600">Manage advance bookings</p>
                </Card.Body>
              </Card>
            </Link>

            <Link to="/admin/notifications">
              <Card className="hover:shadow-lg transition-shadow duration-300 cursor-pointer">
                <Card.Body className="text-center">
                  <div className="text-4xl mb-3">🔔</div>
                  <h3 className="font-semibold text-gray-900 mb-2">Notifications</h3>
                  <p className="text-sm text-gray-600">Send notifications to users</p>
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
                <Link to="/admin/requests">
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
                      <p className="text-xs text-gray-500">
                        {request.user?.name} • {formatDate(request.createdAt)}
                      </p>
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
                <Link to="/admin/bookings">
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
                        <h4 className="font-medium text-gray-900 text-sm">{booking.productName}</h4>
                        {getStatusBadge(booking.status)}
                      </div>
                      <p className="text-xs text-gray-500">
                        {booking.user?.name} • {formatDate(booking.createdAt)}
                      </p>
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
                <Link to="/admin/repairs">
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
                      <p className="text-xs text-gray-500">
                        {repair.user?.name} • {formatDate(repair.createdAt)}
                      </p>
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

export default AdminDashboard;
