import React, { useState, useEffect } from 'react';
import { useNotifications } from '../../context/NotificationContext';
import { notificationsAPI } from '../../services/api';
import Card from '../../components/UI/Card';
import Button from '../../components/UI/Button';
import Input from '../../components/UI/Input';
import Badge from '../../components/UI/Badge';
import LoadingSpinner from '../../components/UI/LoadingSpinner';
import { toast } from 'react-toastify';

const AdminNotifications = () => {
  const { notifications, unreadCount, loading, markAsRead, markAllAsRead, deleteNotification } = useNotifications();
  const [filter, setFilter] = useState('all'); // all, unread, read
  const [showForm, setShowForm] = useState(false);
  const [formData, setFormData] = useState({
    title: '',
    message: '',
    type: 'info',
    targetUsers: 'all'
  });
  const [submitting, setSubmitting] = useState(false);
  const [isMarkingAll, setIsMarkingAll] = useState(false);
  const [deletingId, setDeletingId] = useState(null);

  // Filter notifications based on selected filter
  const filteredNotifications = notifications.filter(notification => {
    switch (filter) {
      case 'unread':
        return !notification.isRead;
      case 'read':
        return notification.isRead;
      default:
        return true;
    }
  });

  const handleMarkAsRead = async (notificationId) => {
    try {
      await markAsRead(notificationId);
    } catch (error) {
      toast.error('Failed to mark notification as read');
    }
  };

  const handleMarkAllAsRead = async () => {
    if (unreadCount === 0) return;
    
    setIsMarkingAll(true);
    try {
      await markAllAsRead();
      toast.success('All notifications marked as read');
    } catch (error) {
      toast.error('Failed to mark all notifications as read');
    } finally {
      setIsMarkingAll(false);
    }
  };

  const handleDelete = async (notificationId) => {
    setDeletingId(notificationId);
    try {
      await deleteNotification(notificationId);
      toast.success('Notification deleted');
    } catch (error) {
      toast.error('Failed to delete notification');
    } finally {
      setDeletingId(null);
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
      // Transform form data to match backend Notification entity structure
      const notificationData = {
        title: formData.title.trim(),
        message: formData.message.trim(),
        type: formData.type.toUpperCase(), // Backend expects uppercase enum values
        targetUsers: formData.targetUsers.toUpperCase(), // Backend expects uppercase enum values
        user: null // For broadcast notifications, user should be null
      };

      console.log('Sending notification data:', notificationData);
      const response = await notificationsAPI.create(notificationData);
      console.log('Notification creation response:', response.data);
      
      toast.success('Notification sent successfully!');
      setFormData({
        title: '',
        message: '',
        type: 'info',
        targetUsers: 'all'
      });
      setShowForm(false);
      // Notifications will be refreshed automatically via NotificationContext
    } catch (error) {
      console.error('Error sending notification:', error);
      const errorMessage = error.response?.data?.message || 'Failed to send notification';
      toast.error(errorMessage);
    } finally {
      setSubmitting(false);
    }
  };

  const getTypeBadge = (type) => {
    const typeConfig = {
      INFO: { variant: 'info', text: 'Info' },
      SUCCESS: { variant: 'success', text: 'Success' },
      WARNING: { variant: 'warning', text: 'Warning' },
      ERROR: { variant: 'danger', text: 'Error' }
    };

    const config = typeConfig[type] || { variant: 'gray', text: type };
    return <Badge variant={config.variant}>{config.text}</Badge>;
  };

  const getTypeIcon = (type) => {
    switch (type) {
      case 'SUCCESS':
        return '✅';
      case 'WARNING':
        return '⚠️';
      case 'ERROR':
        return '❌';
      default:
        return 'ℹ️';
    }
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
              <h1 className="text-3xl font-bold text-gray-900 mb-2">Admin Notifications</h1>
              <p className="text-gray-600">
                {unreadCount > 0 ? `${unreadCount} unread notification${unreadCount > 1 ? 's' : ''}` : 'All caught up!'}
              </p>
            </div>
            <div className="flex space-x-3">
              {unreadCount > 0 && (
                <Button
                  onClick={handleMarkAllAsRead}
                  loading={isMarkingAll}
                  disabled={isMarkingAll}
                  variant="outline"
                >
                  Mark All Read
                </Button>
              )}
              <Button onClick={() => setShowForm(true)}>
                Send Notification
              </Button>
            </div>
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

        {/* Filter Tabs */}
        <div className="mb-6">
          <div className="border-b border-gray-200">
            <nav className="-mb-px flex space-x-8">
              {[
                { key: 'all', label: 'All', count: notifications.length },
                { key: 'unread', label: 'Unread', count: unreadCount },
                { key: 'read', label: 'Read', count: notifications.length - unreadCount }
              ].map((tab) => (
                <button
                  key={tab.key}
                  onClick={() => setFilter(tab.key)}
                  className={`py-2 px-1 border-b-2 font-medium text-sm ${
                    filter === tab.key
                      ? 'border-blue-500 text-blue-600'
                      : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
                  }`}
                >
                  {tab.label}
                  {tab.count > 0 && (
                    <span className={`ml-2 py-0.5 px-2 rounded-full text-xs ${
                      filter === tab.key
                        ? 'bg-blue-100 text-blue-600'
                        : 'bg-gray-100 text-gray-600'
                    }`}>
                      {tab.count}
                    </span>
                  )}
                </button>
              ))}
            </nav>
          </div>
        </div>

        {/* Notifications List */}
        {loading ? (
          <div className="flex justify-center py-12">
            <LoadingSpinner size="large" />
          </div>
        ) : filteredNotifications.length === 0 ? (
          <div className="text-center py-12">
            <div className="text-gray-400 text-6xl mb-4">🔔</div>
            <h3 className="text-lg font-medium text-gray-900 mb-2">
              {filter === 'all' ? 'No notifications yet' : 
               filter === 'unread' ? 'No unread notifications' : 
               'No read notifications'}
            </h3>
            <p className="text-gray-600">
              {filter === 'all' ? 'You\'ll see all notifications here.' :
               filter === 'unread' ? 'You\'re all caught up!' :
               'You haven\'t read any notifications yet.'}
            </p>
          </div>
        ) : (
          <div className="space-y-4">
            {filteredNotifications.map((notification) => (
              <Card key={notification.id} className={`transition-all duration-200 ${
                !notification.isRead ? 'ring-2 ring-blue-200 bg-blue-50' : ''
              }`}>
                <Card.Body>
                  <div className="flex items-start justify-between">
                    <div className="flex items-start space-x-3 flex-1">
                      <div className="text-2xl">
                        {getTypeIcon(notification.type)}
                      </div>
                      <div className="flex-1 min-w-0">
                        <div className="flex items-center space-x-2 mb-2">
                          <h3 className={`text-lg font-semibold ${
                            !notification.isRead ? 'text-gray-900' : 'text-gray-700'
                          }`}>
                            {notification.title}
                          </h3>
                          {getTypeBadge(notification.type)}
                          {!notification.isRead && (
                            <Badge variant="info" size="small">New</Badge>
                          )}
                        </div>
                        <p className="text-gray-700 mb-2">{notification.message}</p>
                        <div className="text-sm text-gray-600 space-y-1">
                          <p>Target: {notification.targetUsers || 'ALL'} users</p>
                          {notification.user && (
                            <p>Recipient: {notification.user.name || notification.user.email}</p>
                          )}
                          <p>Recipients: {notification.recipientCount || 0}</p>
                        </div>
                        <p className="text-sm text-gray-500 mt-2">
                          {formatDate(notification.createdAt)}
                        </p>
                      </div>
                    </div>
                    
                    <div className="flex items-center space-x-2 ml-4">
                      {!notification.isRead && (
                        <Button
                          size="small"
                          variant="outline"
                          onClick={() => handleMarkAsRead(notification.id)}
                        >
                          Mark Read
                        </Button>
                      )}
                      <Button
                        size="small"
                        variant="ghost"
                        onClick={() => handleDelete(notification.id)}
                        loading={deletingId === notification.id}
                        disabled={deletingId === notification.id}
                        className="text-red-600 hover:text-red-800 hover:bg-red-50"
                      >
                        Delete
                      </Button>
                    </div>
                  </div>
                </Card.Body>
              </Card>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};

export default AdminNotifications;
