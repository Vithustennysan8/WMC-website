import React, { useState, useEffect } from 'react';
import { useLocation } from 'react-router-dom';
import { requestsAPI, categoriesAPI } from '../../services/api';
import Card from '../../components/UI/Card';
import Button from '../../components/UI/Button';
import Input from '../../components/UI/Input';
import Badge from '../../components/UI/Badge';
import LoadingSpinner from '../../components/UI/LoadingSpinner';
import { toast } from 'react-toastify';

const ProductRequest = () => {
  const location = useLocation();
  const [formData, setFormData] = useState({
    productName: '',
    categoryId: '',
    description: '',
    expectedPrice: '',
    urgency: 'medium'
  });
  const [errors, setErrors] = useState({});
  const [loading, setLoading] = useState(false);
  const [requests, setRequests] = useState([]);
  const [fetchingRequests, setFetchingRequests] = useState(true);
  const [categories, setCategories] = useState([]);
  const [fetchingCategories, setFetchingCategories] = useState(true);

  const urgencyLevels = [
    { value: 'low', label: 'Low', color: 'success' },
    { value: 'medium', label: 'Medium', color: 'warning' },
    { value: 'high', label: 'High', color: 'danger' }
  ];

  useEffect(() => {
    fetchRequests();
    fetchCategories();
    
    // Pre-fill form if coming from product detail page
    if (location.state?.product) {
      const product = location.state.product;
      setFormData(prev => ({
        ...prev,
        productName: product.name,
        categoryId: product.category?.id || '',
        description: product.description,
        expectedPrice: product.price.toString()
      }));
    }
  }, [location.state]);

  const fetchRequests = async () => {
    setFetchingRequests(true);
    try {
      const response = await requestsAPI.getUserRequests();
      setRequests(response.data);
    } catch (error) {
      toast.error('Failed to fetch requests');
      console.error('Error fetching requests:', error);
    } finally {
      setFetchingRequests(false);
    }
  };

  const fetchCategories = async () => {
    setFetchingCategories(true);
    try {
      const response = await categoriesAPI.getAll();
      setCategories(response.data);
    } catch (error) {
      toast.error('Failed to fetch categories');
      console.error('Error fetching categories:', error);
    } finally {
      setFetchingCategories(false);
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

    if (!formData.productName.trim()) {
      newErrors.productName = 'Product name is required';
    }

    if (!formData.categoryId) {
      newErrors.categoryId = 'Category is required';
    }

    if (!formData.description.trim()) {
      newErrors.description = 'Description is required';
    }

    if (!formData.expectedPrice) {
      newErrors.expectedPrice = 'Expected price is required';
    } else if (isNaN(formData.expectedPrice) || parseFloat(formData.expectedPrice) <= 0) {
      newErrors.expectedPrice = 'Please enter a valid price';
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
      const requestData = {
        ...formData,
        expectedPrice: parseFloat(formData.expectedPrice)
      };
      
      await requestsAPI.create(requestData);
      toast.success('Product request submitted successfully!');
      
      // Reset form
      setFormData({
        productName: '',
        categoryId: '',
        description: '',
        expectedPrice: '',
        urgency: 'medium'
      });
      
      // Refresh requests list
      fetchRequests();
    } catch (error) {
      toast.error('Failed to submit request');
      console.error('Error submitting request:', error);
    } finally {
      setLoading(false);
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
    const urgencyConfig = urgencyLevels.find(level => level.value === urgency);
    return <Badge variant={urgencyConfig?.color || 'gray'}>{urgencyConfig?.label || urgency}</Badge>;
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

  const handleDelete = async (requestId, productName) => {
    if (!window.confirm(`Are you sure you want to delete the request for "${productName}"? This action cannot be undone.`)) {
      return;
    }

    try {
      await requestsAPI.delete(requestId);
      toast.success('Request deleted successfully');
      // Refresh requests list
      fetchRequests();
    } catch (error) {
      toast.error('Failed to delete request');
      console.error('Error deleting request:', error);
    }
  };

  const canDeleteRequest = (request) => {
    // Only allow deletion of pending requests
    return request.status === 'pending';
  };

  return (
    <div className="min-h-screen bg-gray-50">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Header */}
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-gray-900 mb-2">Product Request</h1>
          <p className="text-gray-600">Request products that are not currently in stock</p>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
          {/* Request Form */}
          <Card>
            <Card.Header>
              <h2 className="text-xl font-semibold text-gray-900">Submit New Request</h2>
            </Card.Header>
            <Card.Body>
              <form onSubmit={handleSubmit} className="space-y-6">
                <Input
                  label="Product Name"
                  name="productName"
                  value={formData.productName}
                  onChange={handleChange}
                  error={errors.productName}
                  required
                  placeholder="Enter product name"
                />

                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Category <span className="text-red-500">*</span>
                  </label>
                  <select
                    name="categoryId"
                    value={formData.categoryId}
                    onChange={handleChange}
                    className={`input-field ${errors.categoryId ? 'border-red-500 focus:ring-red-500' : ''}`}
                    disabled={fetchingCategories}
                  >
                    <option value="">Select Category</option>
                    {categories.map(category => (
                      <option key={category.id} value={category.id}>
                        {category.name}
                      </option>
                    ))}
                  </select>
                  {errors.categoryId && (
                    <p className="mt-1 text-sm text-red-600">{errors.categoryId}</p>
                  )}
                </div>

                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Description <span className="text-red-500">*</span>
                  </label>
                  <textarea
                    name="description"
                    value={formData.description}
                    onChange={handleChange}
                    rows={4}
                    className={`input-field ${errors.description ? 'border-red-500 focus:ring-red-500' : ''}`}
                    placeholder="Describe the product you're looking for"
                  />
                  {errors.description && (
                    <p className="mt-1 text-sm text-red-600">{errors.description}</p>
                  )}
                </div>

                <Input
                  label="Expected Price"
                  type="number"
                  name="expectedPrice"
                  value={formData.expectedPrice}
                  onChange={handleChange}
                  error={errors.expectedPrice}
                  required
                  placeholder="Enter expected price"
                  step="0.01"
                  min="0"
                />

                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Urgency Level
                  </label>
                  <select
                    name="urgency"
                    value={formData.urgency}
                    onChange={handleChange}
                    className="input-field"
                  >
                    {urgencyLevels.map(level => (
                      <option key={level.value} value={level.value}>
                        {level.label}
                      </option>
                    ))}
                  </select>
                </div>

                <Button
                  type="submit"
                  className="w-full"
                  loading={loading}
                  disabled={loading}
                >
                  {loading ? <LoadingSpinner size="small" /> : 'Submit Request'}
                </Button>
              </form>
            </Card.Body>
          </Card>

          {/* Request History */}
          <Card>
            <Card.Header>
              <h2 className="text-xl font-semibold text-gray-900">Request History</h2>
            </Card.Header>
            <Card.Body>
              {fetchingRequests ? (
                <div className="flex justify-center py-8">
                  <LoadingSpinner />
                </div>
              ) : requests.length === 0 ? (
                <div className="text-center py-8">
                  <div className="text-gray-400 text-4xl mb-4">📝</div>
                  <p className="text-gray-500">No requests submitted yet</p>
                </div>
              ) : (
                <div className="space-y-4">
                  {requests.map((request) => (
                    <div key={request.id} className="border border-gray-200 rounded-lg p-4">
                      <div className="flex justify-between items-start mb-2">
                        <h3 className="font-semibold text-gray-900">{request.productName}</h3>
                        <div className="flex gap-2 items-center">
                          {getStatusBadge(request.status)}
                          {getUrgencyBadge(request.urgency)}
                          {canDeleteRequest(request) && (
                            <Button
                              variant="danger"
                              size="small"
                              onClick={() => handleDelete(request.id, request.productName)}
                              className="ml-2"
                            >
                              Delete
                            </Button>
                          )}
                        </div>
                      </div>
                      
                      <p className="text-sm text-gray-600 mb-2">{request.description}</p>
                      
                      <div className="flex justify-between items-center text-sm text-gray-500">
                        <span>Category: {request.category?.replace('-', ' ')}</span>
                        <span>Price: {formatPrice(request.expectedPrice)}</span>
                      </div>
                      
                      <div className="flex justify-between items-center text-xs text-gray-400 mt-2">
                        <span>Submitted: {formatDate(request.createdAt)}</span>
                        {request.adminReply && (
                          <span className="text-blue-600">Admin replied</span>
                        )}
                      </div>
                      
                      {request.adminReply && (
                        <div className="mt-3 p-3 bg-blue-50 rounded-lg">
                          <p className="text-sm text-blue-800">
                            <strong>Admin Reply:</strong> {request.adminReply}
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
      </div>
    </div>
  );
};

export default ProductRequest;
