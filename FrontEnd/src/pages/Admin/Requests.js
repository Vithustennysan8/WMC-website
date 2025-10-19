import React, { useState, useEffect } from 'react';
import { requestsAPI } from '../../services/api';
import Card from '../../components/UI/Card';
import Button from '../../components/UI/Button';
import Input from '../../components/UI/Input';
import Badge from '../../components/UI/Badge';
import LoadingSpinner from '../../components/UI/LoadingSpinner';
import { toast } from 'react-toastify';

const AdminRequests = () => {
  const [requests, setRequests] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedRequest, setSelectedRequest] = useState(null);
  const [replyText, setReplyText] = useState('');
  const [updating, setUpdating] = useState(false);

  useEffect(() => {
    fetchRequests();
  }, []);

  const fetchRequests = async () => {
    setLoading(true);
    try {
      const response = await requestsAPI.getAll();
      console.log('Requests API Response:', response.data);
      setRequests(response.data.requests || response.data || []);
    } catch (error) {
      toast.error('Failed to fetch requests');
      console.error('Error fetching requests:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleStatusUpdate = async (requestId, status) => {
    try {
      await requestsAPI.updateStatus(requestId, status);
      toast.success(`Request ${status} successfully!`);
      fetchRequests();
    } catch (error) {
      toast.error('Failed to update request status');
      console.error('Error updating request:', error);
    }
  };

  const handleReply = async (requestId) => {
    if (!replyText.trim()) {
      toast.error('Please enter a reply message');
      return;
    }

    setUpdating(true);
    try {
      await requestsAPI.update(requestId, { adminReply: replyText });
      toast.success('Reply sent successfully!');
      setReplyText('');
      setSelectedRequest(null);
      fetchRequests();
    } catch (error) {
      toast.error('Failed to send reply');
      console.error('Error sending reply:', error);
    } finally {
      setUpdating(false);
    }
  };

  const getStatusBadge = (status) => {
    const statusConfig = {
      pending: { variant: 'warning', text: 'Pending' },
      approved: { variant: 'success', text: 'Approved' },
      rejected: { variant: 'danger', text: 'Rejected' }
    };

    const config = statusConfig[status] || { variant: 'gray', text: status };
    return <Badge variant={config.variant}>{config.text}</Badge>;
  };

  const getUrgencyBadge = (urgency) => {
    const urgencyConfig = {
      low: { variant: 'success', text: 'Low' },
      medium: { variant: 'warning', text: 'Medium' },
      high: { variant: 'danger', text: 'High' }
    };

    const config = urgencyConfig[urgency] || { variant: 'gray', text: urgency };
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

  const formatPrice = (price) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD'
    }).format(price);
  };

  return (
    <div className="min-h-screen bg-gray-50">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Header */}
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-gray-900 mb-2">Product Requests</h1>
          <p className="text-gray-600">Manage user product requests</p>
        </div>

        {loading ? (
          <div className="flex justify-center py-12">
            <LoadingSpinner size="large" />
          </div>
        ) : (
          <div className="space-y-6">
            {requests.map((request) => (
              <Card key={request.id}>
                <Card.Body>
                  <div className="flex justify-between items-start mb-4">
                    <div>
                      <h3 className="text-lg font-semibold text-gray-900 mb-1">
                        {request.productName}
                      </h3>
                      <p className="text-sm text-gray-600">
                        Requested by: {request.user?.name} ({request.user?.email})
                      </p>
                    </div>
                    <div className="flex gap-2">
                      {getStatusBadge(request.status)}
                      {getUrgencyBadge(request.urgency)}
                    </div>
                  </div>

                  <div className="grid grid-cols-1 md:grid-cols-3 gap-4 mb-4">
                    <div>
                      <span className="text-sm font-medium text-gray-700">Category:</span>
                      <span className="ml-2 text-sm text-gray-600 capitalize">
                        {request.category?.replace('-', ' ')}
                      </span>
                    </div>
                    <div>
                      <span className="text-sm font-medium text-gray-700">Expected Price:</span>
                      <span className="ml-2 text-sm text-gray-600">
                        {formatPrice(request.expectedPrice)}
                      </span>
                    </div>
                    <div>
                      <span className="text-sm font-medium text-gray-700">Submitted:</span>
                      <span className="ml-2 text-sm text-gray-600">
                        {formatDate(request.createdAt)}
                      </span>
                    </div>
                  </div>

                  <div className="mb-4">
                    <span className="text-sm font-medium text-gray-700">Description:</span>
                    <p className="text-sm text-gray-600 mt-1">{request.description}</p>
                  </div>

                  {request.adminReply && (
                    <div className="mb-4 p-3 bg-blue-50 rounded-lg">
                      <span className="text-sm font-medium text-blue-900">Admin Reply:</span>
                      <p className="text-sm text-blue-800 mt-1">{request.adminReply}</p>
                    </div>
                  )}

                  <div className="flex flex-wrap gap-2">
                    {request.status === 'pending' && (
                      <>
                        <Button
                          size="small"
                          onClick={() => handleStatusUpdate(request.id, 'approved')}
                        >
                          Approve
                        </Button>
                        <Button
                          variant="danger"
                          size="small"
                          onClick={() => handleStatusUpdate(request.id, 'rejected')}
                        >
                          Reject
                        </Button>
                      </>
                    )}
                    
                    <Button
                      variant="outline"
                      size="small"
                      onClick={() => setSelectedRequest(selectedRequest === request.id ? null : request.id)}
                    >
                      {selectedRequest === request.id ? 'Hide Reply' : 'Reply'}
                    </Button>
                  </div>

                  {selectedRequest === request.id && (
                    <div className="mt-4 p-4 bg-gray-50 rounded-lg">
                      <div className="mb-3">
                        <label className="block text-sm font-medium text-gray-700 mb-2">
                          Reply to User
                        </label>
                        <textarea
                          value={replyText}
                          onChange={(e) => setReplyText(e.target.value)}
                          rows={3}
                          className="input-field"
                          placeholder="Enter your reply to the user..."
                        />
                      </div>
                      <div className="flex gap-2">
                        <Button
                          size="small"
                          onClick={() => handleReply(request.id)}
                          loading={updating}
                          disabled={updating}
                        >
                          {updating ? <LoadingSpinner size="small" /> : 'Send Reply'}
                        </Button>
                        <Button
                          variant="outline"
                          size="small"
                          onClick={() => {
                            setSelectedRequest(null);
                            setReplyText('');
                          }}
                        >
                          Cancel
                        </Button>
                      </div>
                    </div>
                  )}
                </Card.Body>
              </Card>
            ))}
          </div>
        )}

        {requests.length === 0 && !loading && (
          <div className="text-center py-12">
            <div className="text-gray-400 text-6xl mb-4">📝</div>
            <h3 className="text-lg font-medium text-gray-900 mb-2">No requests found</h3>
            <p className="text-gray-600">No product requests have been submitted yet</p>
          </div>
        )}
      </div>
    </div>
  );
};

export default AdminRequests;
