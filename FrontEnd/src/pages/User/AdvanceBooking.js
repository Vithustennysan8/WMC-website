import React, { useState, useEffect } from 'react';
import { useLocation } from 'react-router-dom';
import { bookingsAPI, productsAPI } from '../../services/api';
import Card from '../../components/UI/Card';
import Button from '../../components/UI/Button';
import Input from '../../components/UI/Input';
import Badge from '../../components/UI/Badge';
import LoadingSpinner from '../../components/UI/LoadingSpinner';
import { toast } from 'react-toastify';

const AdvanceBooking = () => {
  const location = useLocation();
  const [formData, setFormData] = useState({
    productId: '',
    quantity: 1,
    preferredDate: '',
    notes: ''
  });
  const [errors, setErrors] = useState({});
  const [loading, setLoading] = useState(false);
  const [bookings, setBookings] = useState([]);
  const [products, setProducts] = useState([]);
  const [fetchingData, setFetchingData] = useState(true);

  useEffect(() => {
    fetchData();
    
    // Pre-fill form if coming from product detail page
    if (location.state?.product) {
      const product = location.state.product;
      setFormData(prev => ({
        ...prev,
        productId: product.id.toString()
      }));
    }
  }, [location.state]);

  const fetchData = async () => {
    setFetchingData(true);
    try {
      const [bookingsRes, productsRes] = await Promise.all([
        bookingsAPI.getUserBookings(),
        productsAPI.getAll({ limit: 100 })
      ]);

      setBookings(bookingsRes.data);
      setProducts(productsRes.data.products || []);
    } catch (error) {
      toast.error('Failed to fetch data');
      console.error('Error fetching data:', error);
    } finally {
      setFetchingData(false);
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

    if (!formData.productId) {
      newErrors.productId = 'Please select a product';
    }

    if (!formData.quantity || formData.quantity < 1) {
      newErrors.quantity = 'Quantity must be at least 1';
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
      const bookingData = {
        ...formData,
        quantity: parseInt(formData.quantity)
      };
      
      await bookingsAPI.create(bookingData);
      toast.success('Advance booking submitted successfully!');
      
      // Reset form
      setFormData({
        productId: '',
        quantity: 1,
        preferredDate: '',
        notes: ''
      });
      
      // Refresh bookings list
      fetchData();
    } catch (error) {
      toast.error('Failed to submit booking');
      console.error('Error submitting booking:', error);
    } finally {
      setLoading(false);
    }
  };

  const getStatusBadge = (status) => {
    const statusConfig = {
      pending: { variant: 'warning', text: 'Pending' },
      confirmed: { variant: 'success', text: 'Confirmed' },
      cancelled: { variant: 'danger', text: 'Cancelled' },
      completed: { variant: 'success', text: 'Completed' }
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

  const formatPrice = (price) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD'
    }).format(price);
  };

  const getProductName = (productId) => {
    const product = products.find(p => p.id === parseInt(productId));
    return product ? product.name : 'Unknown Product';
  };

  const getProductPrice = (productId) => {
    const product = products.find(p => p.id === parseInt(productId));
    return product ? product.price : 0;
  };

  const canDeleteBooking = (booking) => {
    // Only allow deletion of pending bookings
    return booking.status === 'pending';
  };

  const handleDelete = async (bookingId) => {
    if (!window.confirm('Are you sure you want to delete this booking? This action cannot be undone.')) {
      return;
    }
    
    try {
      await bookingsAPI.delete(bookingId);
      toast.success('Booking deleted successfully');
      // Refresh bookings list
      fetchData();
    } catch (error) {
      toast.error('Failed to delete booking');
      console.error('Error deleting booking:', error);
    }
  };

  return (
    <div className="min-h-screen bg-gray-50">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {/* Header */}
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-gray-900 mb-2">Advance Booking</h1>
          <p className="text-gray-600">Book products in advance to secure your purchase</p>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
          {/* Booking Form */}
          <Card>
            <Card.Header>
              <h2 className="text-xl font-semibold text-gray-900">Create New Booking</h2>
            </Card.Header>
            <Card.Body>
              <form onSubmit={handleSubmit} className="space-y-6">
                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Select Product <span className="text-red-500">*</span>
                  </label>
                  <select
                    name="productId"
                    value={formData.productId}
                    onChange={handleChange}
                    className={`input-field ${errors.productId ? 'border-red-500 focus:ring-red-500' : ''}`}
                  >
                    <option value="">Choose a product...</option>
                    {products.map(product => (
                      <option key={product.id} value={product.id}>
                        {product.name} - {formatPrice(product.price)} (Qty: {product.quantity})
                      </option>
                    ))}
                  </select>
                  {errors.productId && (
                    <p className="mt-1 text-sm text-red-600">{errors.productId}</p>
                  )}
                </div>

                <Input
                  label="Quantity"
                  type="number"
                  name="quantity"
                  value={formData.quantity}
                  onChange={handleChange}
                  error={errors.quantity}
                  required
                  min="1"
                  placeholder="Enter quantity"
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

                <div>
                  <label className="block text-sm font-medium text-gray-700 mb-2">
                    Additional Notes
                  </label>
                  <textarea
                    name="notes"
                    value={formData.notes}
                    onChange={handleChange}
                    rows={3}
                    className="input-field"
                    placeholder="Any special requirements or notes..."
                  />
                </div>

                {formData.productId && (
                  <div className="bg-blue-50 p-4 rounded-lg">
                    <h4 className="font-medium text-blue-900 mb-2">Booking Summary</h4>
                    <div className="text-sm text-blue-800">
                      <p><strong>Product:</strong> {getProductName(formData.productId)}</p>
                      <p><strong>Quantity:</strong> {formData.quantity}</p>
                      <p><strong>Unit Price:</strong> {formatPrice(getProductPrice(formData.productId))}</p>
                      <p><strong>Total:</strong> {formatPrice(getProductPrice(formData.productId) * formData.quantity)}</p>
                    </div>
                  </div>
                )}

                <Button
                  type="submit"
                  className="w-full"
                  loading={loading}
                  disabled={loading}
                >
                  {loading ? <LoadingSpinner size="small" /> : 'Submit Booking'}
                </Button>
              </form>
            </Card.Body>
          </Card>

          {/* Booking History */}
          <Card>
            <Card.Header>
              <h2 className="text-xl font-semibold text-gray-900">Booking History</h2>
            </Card.Header>
            <Card.Body>
              {fetchingData ? (
                <div className="flex justify-center py-8">
                  <LoadingSpinner />
                </div>
              ) : bookings.length === 0 ? (
                <div className="text-center py-8">
                  <div className="text-gray-400 text-4xl mb-4">📅</div>
                  <p className="text-gray-500">No bookings yet</p>
                </div>
              ) : (
                <div className="space-y-4">
                  {bookings.map((booking) => (
                    <div key={booking.id} className="border border-gray-200 rounded-lg p-4">
                      <div className="flex justify-between items-start mb-2">
                        <h3 className="font-semibold text-gray-900">
                          {booking.product}
                        </h3>
                        <div className="flex gap-2 items-center">
                          {getStatusBadge(booking.status)}
                          {canDeleteBooking(booking) && (
                            <Button
                              variant="danger"
                              size="small"
                              onClick={() => handleDelete(booking.id)}
                              className="ml-2"
                            >
                              Delete
                            </Button>
                          )}
                        </div>
                      </div>
                      
                      <div className="grid grid-cols-2 gap-4 text-sm text-gray-600 mb-2">
                        <div>
                          <span className="font-medium">Quantity:</span> {booking.quantity}
                        </div>
                        <div>
                          <span className="font-medium">Total:</span> {formatPrice(booking.totalAmount)}
                        </div>
                        <div>
                          <span className="font-medium">Preferred Date:</span> {formatDate(booking.preferredDate)}
                        </div>
                        <div>
                          <span className="font-medium">Booked:</span> {formatDate(booking.createdAt)}
                        </div>
                      </div>
                      
                      {booking.notes && (
                        <div className="text-sm text-gray-600 mb-2">
                          <span className="font-medium">Notes:</span> {booking.notes}
                        </div>
                      )}
                      
                      {booking.adminNotes && (
                        <div className="mt-3 p-3 bg-blue-50 rounded-lg">
                          <p className="text-sm text-blue-800">
                            <strong>Admin Notes:</strong> {booking.adminNotes}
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

export default AdvanceBooking;
