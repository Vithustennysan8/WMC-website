import React, { useState, useEffect } from 'react';
import { notificationsAPI } from '../../services/api';
import Card from '../../components/UI/Card';
import Button from '../../components/UI/Button';
import Input from '../../components/UI/Input';
import Badge from '../../components/UI/Badge';
import LoadingSpinner from '../../components/UI/LoadingSpinner';
import { toast } from 'react-toastify';

const AdminNotifications = () => {
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [formData, setFormData] = useState({
    title: '',
    message: '',
    type: 'info',
    targetUsers: 'all'
  });
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    fetchNotifications();
  }, []);

  const fetchNotifications = async () => {
    setLoading(true);
    try {
      const response = await notificationsAPI.getAll();
      console.log('Notifications API Response:', response.data);
      setNotifications(response.data.notifications || response.data || []);
    } catch (error) {
      toast.error('Failed to fetch notifications');
      console.error('Error fetching notifications:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (!formData.title.trim() || !formData.message.trim()) {
      toast.error('Please fill in all required fields');
      return;
    }

    setSubmitting(true);
    try {
      await notificationsAPI.create(formData);
      toast.success('Notification sent successfully!');
      setFormData({
        title: '',
        message: '',
        type: 'info',
        targetUsers: 'all'
      });
      setShowForm(false);
      fetchNotifications();
    } catch (error) {
      toast.error('Failed to send notification');
      console.error('Error sending notification:', error);
    } finally {
      setSubmitting(false);
    }
  };

  const getTypeBadge = (type) => {
    const typeConfig = {
      info: { variant: 'info', text: 'Info' },
      success: { variant: 'success', text: 'Success' },
      warning: { variant: 'warning', text: 'Warning' },
      error: { variant: 'danger', text: 'Error' }
    };

    const config = typeConfig[type] || { variant: 'gray', text: type };
    return <Badge variant={config.variant}>{config.text}</Badge>;
  };

  const formatDate = (dateString) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  };

  return (
    <div className="min-h-screen bg-gray-50">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="mb-8">
          <div className="flex justify-between items-center">
            <div>
              <h1 className="text-3xl font-bold text-gray-900 mb-2">Notifications</h1>
              <p className="text-gray-600">Send notifications to users</p>
            </div>
            <Button onClick={() => setShowForm(true)}>
              Send Notification
            </Button>
          </div>
        </div>

        {/* Send Notification Form */}
        {showForm && (
          <Card className="mb-8">
            <Card.Header>
              <div className="flex justify-between items-center">
                <h2 className="text-xl font-semibold text-gray-900">Send New Notification</h2>
                <Button variant="ghost" onClick={() => setShowForm(false)}>
                  ✕
                </Button>
              </div>
            </Card.Header>
            <Card.Body>
              <form onSubmit={handleSubmit} className="space-y-6">
                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                  <Input
                    label="Title"
                    name="title"
                    value={formData.title}
                    onChange={handleChange}
                    required
                    placeholder="Notification title"
                  />

                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-2">
                      Type
                    </label>
                    <select
                      name="type"
                      value={formData.type}
                      onChange={handleChange}
                      className="input-field"
                    >
                      <option value="info">Info</option>
                      <option value="success">Success</option>
                      <option value="warning">Warning</option>
                      <option value="error">Error</option>
                    </select>
                  </div>
                </div>

                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Message
                  </label>
                  <textarea
                    name="message"
                    value={formData.message}
                    onChange={handleChange}
                    rows={4}
                    className="input-field"
                    placeholder="Enter notification message"
                    required
                  />
                </div>

                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Target Users
                  </label>
                  <select
                    name="targetUsers"
                    value={formData.targetUsers}
                    onChange={handleChange}
                    className="input-field"
                  >
                    <option value="all">All Users</option>
                    <option value="users">Regular Users Only</option>
                    <option value="admins">Admins Only</option>
                  </select>
                </div>

                <div className="flex justify-end space-x-4">
                  <Button type="button" variant="outline" onClick={() => setShowForm(false)}>
                    Cancel
                  </Button>
                  <Button type="submit" loading={submitting} disabled={submitting}>
                    {submitting ? <LoadingSpinner size="small" /> : 'Send Notification'}
                  </Button>
                </div>
              </form>
            </Card.Body>
          </Card>
        )}

        {/* Notifications List */}
        {loading ? (
          <div className="flex justify-center py-12">
            <LoadingSpinner size="large" />
          </div>
        ) : (
          <div className="space-y-6">
            {notifications.map((notification) => (
              <Card key={notification.id}>
                <Card.Body>
                  <div className="flex justify-between items-start mb-4">
                    <div>
                      <h3 className="text-lg font-semibold text-gray-900 mb-1">
                        {notification.title}
                      </h3>
                      <p className="text-sm text-gray-600">
                        Sent to: {notification.targetUsers} users
                      </p>
                    </div>
                    {getTypeBadge(notification.type)}
                  </div>

                  <div className="mb-4">
                    <p className="text-gray-700">{notification.message}</p>
                  </div>

                  <div className="flex justify-between items-center text-sm text-gray-500">
                    <span>Sent: {formatDate(notification.createdAt)}</span>
                    <span>Recipients: {notification.recipientCount || 0}</span>
                  </div>
                </Card.Body>
              </Card>
            ))}
          </div>
        )}

        {notifications.length === 0 && !loading && (
          <div className="text-center py-12">
            <div className="text-gray-400 text-6xl mb-4">🔔</div>
            <h3 className="text-lg font-medium text-gray-900 mb-2">No notifications found</h3>
            <p className="text-gray-600">No notifications have been sent yet</p>
          </div>
        )}
      </div>
    </div>
  );
};

export default AdminNotifications;
