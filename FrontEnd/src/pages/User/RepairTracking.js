import React, { useState, useEffect } from 'react';
import { repairAPI } from '../../services/api';
import Card from '../../components/UI/Card';
import Button from '../../components/UI/Button';
import Input from '../../components/UI/Input';
import Badge from '../../components/UI/Badge';
import LoadingSpinner from '../../components/UI/LoadingSpinner';
import { toast } from 'react-toastify';

const RepairTracking = () => {
  const [formData, setFormData] = useState({
    deviceModel: '',
    issue: '',
    description: '',
    contactNumber: '',
    preferredDate: ''
  });
  const [errors, setErrors] = useState({});
  const [loading, setLoading] = useState(false);
  const [repairs, setRepairs] = useState([]);
  const [fetchingRepairs, setFetchingRepairs] = useState(true);

  useEffect(() => {
    fetchRepairs();
  }, []);

  const fetchRepairs = async () => {
    setFetchingRepairs(true);
    try {
      const response = await repairAPI.getUserRepairs();
      setRepairs(response.data);
    } catch (error) {
      toast.error('Failed to fetch repair requests');
      console.error('Error fetching repairs:', error);
    } finally {
      setFetchingRepairs(false);
    }
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
    // Clear error when user starts typing
    if (errors[name]) {
      setErrors(prev => ({
        ...prev,
        [name]: ''
      }));
    }
  };

  const validateForm = () => {
    const newErrors = {};

    if (!formData.deviceModel.trim()) {
      newErrors.deviceModel = 'Device model is required';
    }

    if (!formData.issue.trim()) {
      newErrors.issue = 'Issue description is required';
    }

    if (!formData.description.trim()) {
      newErrors.description = 'Detailed description is required';
    }

    if (!formData.contactNumber.trim()) {
      newErrors.contactNumber = 'Contact number is required';
    } else if (!/^\+?[\d\s-()]+$/.test(formData.contactNumber)) {
      newErrors.contactNumber = 'Please enter a valid phone number';
    }

    if (!formData.preferredDate) {
      newErrors.preferredDate = 'Preferred date is required';
    } else {
      const selectedDate = new Date(formData.preferredDate);
      const today = new Date();
      today.setHours(0, 0, 0, 0);
      
      if (selectedDate < today) {
        newErrors.preferredDate = 'Preferred date cannot be in the past';
      }
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (!validateForm()) {
      return;
    }

    setLoading(true);
    try {
      await repairAPI.create(formData);
      toast.success('Repair request submitted successfully!');
      
      // Reset form
      setFormData({
        deviceModel: '',
        issue: '',
        description: '',
        contactNumber: '',
        preferredDate: ''
      });
      
      // Refresh repairs list
      fetchRepairs();
    } catch (error) {
      toast.error('Failed to submit repair request');
      console.error('Error submitting repair request:', error);
    } finally {
      setLoading(false);
    }
  };

  const getStatusBadge = (status) => {
    const statusConfig = {
      pending: { variant: 'warning', text: 'Pending' },
      'in-progress': { variant: 'info', text: 'In Progress' },
      completed: { variant: 'success', text: 'Completed' },
      cancelled: { variant: 'danger', text: 'Cancelled' }
    };

    const config = statusConfig[status] || { variant: 'gray', text: status };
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

  const getStatusIcon = (status) => {
    const icons = {
      pending: '⏳',
      'in-progress': '🔧',
      completed: '✅',
      cancelled: '❌'
    };
    return icons[status] || '📱';
  };

  return (
    <div className="min-h-screen bg-gray-50">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Header */}
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-gray-900 mb-2">Repair Tracking</h1>
          <p className="text-gray-600">Submit repair requests and track their progress</p>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
          {/* Repair Request Form */}
          <Card>
            <Card.Header>
              <h2 className="text-xl font-semibold text-gray-900">Submit Repair Request</h2>
            </Card.Header>
            <Card.Body>
              <form onSubmit={handleSubmit} className="space-y-6">
                <Input
                  label="Device Model"
                  name="deviceModel"
                  value={formData.deviceModel}
                  onChange={handleChange}
                  error={errors.deviceModel}
                  required
                  placeholder="e.g., iPhone 13, Samsung Galaxy S21"
                />

                <Input
                  label="Issue Type"
                  name="issue"
                  value={formData.issue}
                  onChange={handleChange}
                  error={errors.issue}
                  required
                  placeholder="e.g., Screen cracked, Battery replacement"
                />

                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Detailed Description <span className="text-red-500">*</span>
                  </label>
                  <textarea
                    name="description"
                    value={formData.description}
                    onChange={handleChange}
                    rows={4}
                    className={`input-field ${errors.description ? 'border-red-500 focus:ring-red-500' : ''}`}
                    placeholder="Describe the problem in detail..."
                  />
                  {errors.description && (
                    <p className="mt-1 text-sm text-red-600">{errors.description}</p>
                  )}
                </div>

                <Input
                  label="Contact Number"
                  type="tel"
                  name="contactNumber"
                  value={formData.contactNumber}
                  onChange={handleChange}
                  error={errors.contactNumber}
                  required
                  placeholder="Enter your contact number"
                />

                <Input
                  label="Preferred Date"
                  type="date"
                  name="preferredDate"
                  value={formData.preferredDate}
                  onChange={handleChange}
                  error={errors.preferredDate}
                  required
                />

                <Button
                  type="submit"
                  className="w-full"
                  loading={loading}
                  disabled={loading}
                >
                  {loading ? <LoadingSpinner size="small" /> : 'Submit Repair Request'}
                </Button>
              </form>
            </Card.Body>
          </Card>

          {/* Repair History */}
          <Card>
            <Card.Header>
              <h2 className="text-xl font-semibold text-gray-900">Repair History</h2>
            </Card.Header>
            <Card.Body>
              {fetchingRepairs ? (
                <div className="flex justify-center py-8">
                  <LoadingSpinner />
                </div>
              ) : repairs.length === 0 ? (
                <div className="text-center py-8">
                  <div className="text-gray-400 text-4xl mb-4">🔧</div>
                  <p className="text-gray-500">No repair requests yet</p>
                </div>
              ) : (
                <div className="space-y-4">
                  {repairs.map((repair) => (
                    <div key={repair.id} className="border border-gray-200 rounded-lg p-4">
                      <div className="flex justify-between items-start mb-3">
                        <div className="flex items-center gap-2">
                          <span className="text-2xl">{getStatusIcon(repair.status)}</span>
                          <div>
                            <h3 className="font-semibold text-gray-900">{repair.deviceModel}</h3>
                            <p className="text-sm text-gray-600">{repair.issue}</p>
                          </div>
                        </div>
                        {getStatusBadge(repair.status)}
                      </div>
                      
                      <div className="text-sm text-gray-600 mb-3">
                        <p><strong>Description:</strong> {repair.description}</p>
                      </div>
                      
                      <div className="grid grid-cols-2 gap-4 text-sm text-gray-500 mb-3">
                        <div>
                          <span className="font-medium">Contact:</span> {repair.contactNumber}
                        </div>
                        <div>
                          <span className="font-medium">Preferred Date:</span> {formatDate(repair.preferredDate)}
                        </div>
                        <div>
                          <span className="font-medium">Submitted:</span> {formatDate(repair.createdAt)}
                        </div>
                        {repair.estimatedCost && (
                          <div>
                            <span className="font-medium">Est. Cost:</span> ${repair.estimatedCost}
                          </div>
                        )}
                      </div>
                      
                      {repair.adminNotes && (
                        <div className="mt-3 p-3 bg-blue-50 rounded-lg">
                          <p className="text-sm text-blue-800">
                            <strong>Admin Notes:</strong> {repair.adminNotes}
                          </p>
                        </div>
                      )}
                      
                      {repair.completionDate && (
                        <div className="mt-3 p-3 bg-green-50 rounded-lg">
                          <p className="text-sm text-green-800">
                            <strong>Completed:</strong> {formatDate(repair.completionDate)}
                          </p>
                        </div>
                      )}
                    </div>
                  ))}
                </div>
              )}
            </Card.Body>
          </Card>
        </div>

        {/* Repair Status Guide */}
        <div className="mt-8">
          <Card>
            <Card.Header>
              <h2 className="text-xl font-semibold text-gray-900">Repair Status Guide</h2>
            </Card.Header>
            <Card.Body>
              <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
                <div className="text-center">
                  <div className="text-3xl mb-2">⏳</div>
                  <h3 className="font-semibold text-gray-900 mb-1">Pending</h3>
                  <p className="text-sm text-gray-600">Your request is being reviewed</p>
                </div>
                <div className="text-center">
                  <div className="text-3xl mb-2">🔧</div>
                  <h3 className="font-semibold text-gray-900 mb-1">In Progress</h3>
                  <p className="text-sm text-gray-600">Repair work is ongoing</p>
                </div>
                <div className="text-center">
                  <div className="text-3xl mb-2">✅</div>
                  <h3 className="font-semibold text-gray-900 mb-1">Completed</h3>
                  <p className="text-sm text-gray-600">Repair is finished and ready</p>
                </div>
                <div className="text-center">
                  <div className="text-3xl mb-2">❌</div>
                  <h3 className="font-semibold text-gray-900 mb-1">Cancelled</h3>
                  <p className="text-sm text-gray-600">Request was cancelled</p>
                </div>
              </div>
            </Card.Body>
          </Card>
        </div>
      </div>
    </div>
  );
};

export default RepairTracking;
