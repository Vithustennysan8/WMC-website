import React, { useState, useEffect } from 'react';
import { bookingsAPI } from '../../services/api';
import Card from '../../components/UI/Card';
import Button from '../../components/UI/Button';
import Badge from '../../components/UI/Badge';
import LoadingSpinner from '../../components/UI/LoadingSpinner';
import { toast } from 'react-toastify';

const AdminBookings = () => {
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchBookings();
  }, []);

  const fetchBookings = async () => {
    setLoading(true);
    try {
      const response = await bookingsAPI.getAll();
      console.log('Bookings API Response:', response.data);
      setBookings(response.data.bookings || response.data || []);
    } catch (error) {
      toast.error('Failed to fetch bookings');
      console.error('Error fetching bookings:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleStatusUpdate = async (bookingId, status) => {
    try {
      await bookingsAPI.updateStatus(bookingId, status);
      toast.success(`Booking ${status} successfully!`);
      fetchBookings();
    } catch (error) {
      toast.error('Failed to update booking status');
      console.error('Error updating booking:', error);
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

  return (
    <div className="min-h-screen bg-gray-50">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-gray-900 mb-2">Advance Bookings</h1>
          <p className="text-gray-600">Manage user advance bookings</p>
        </div>

        {loading ? (
          <div className="flex justify-center py-12">
            <LoadingSpinner size="large" />
          </div>
        ) : (
          <div className="space-y-6">
            {bookings.map((booking) => (
              <Card key={booking.id}>
                <Card.Body>
                  <div className="flex justify-between items-start mb-4">
                    <div>
                      <h3 className="text-lg font-semibold text-gray-900 mb-1">
                        {booking.productName}
                      </h3>
                      <p className="text-sm text-gray-600">
                        Booked by: {booking.user?.name} ({booking.user?.email})
                      </p>
                    </div>
                    {getStatusBadge(booking.status)}
                  </div>

                  <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-4">
                    <div>
                      <span className="text-sm font-medium text-gray-700">Quantity:</span>
                      <span className="ml-2 text-sm text-gray-600">{booking.quantity}</span>
                    </div>
                    <div>
                      <span className="text-sm font-medium text-gray-700">Total Amount:</span>
                      <span className="ml-2 text-sm text-gray-600">{formatPrice(booking.totalAmount)}</span>
                    </div>
                    <div>
                      <span className="text-sm font-medium text-gray-700">Preferred Date:</span>
                      <span className="ml-2 text-sm text-gray-600">{formatDate(booking.preferredDate)}</span>
                    </div>
                    <div>
                      <span className="text-sm font-medium text-gray-700">Booked:</span>
                      <span className="ml-2 text-sm text-gray-600">{formatDate(booking.createdAt)}</span>
                    </div>
                  </div>

                  {booking.notes && (
                    <div className="mb-4">
                      <span className="text-sm font-medium text-gray-700">Notes:</span>
                      <p className="text-sm text-gray-600 mt-1">{booking.notes}</p>
                    </div>
                  )}

                  {booking.adminNotes && (
                    <div className="mb-4 p-3 bg-blue-50 rounded-lg">
                      <span className="text-sm font-medium text-blue-900">Admin Notes:</span>
                      <p className="text-sm text-blue-800 mt-1">{booking.adminNotes}</p>
                    </div>
                  )}

                  <div className="flex flex-wrap gap-2">
                    {booking.status === 'pending' && (
                      <>
                        <Button
                          size="small"
                          onClick={() => handleStatusUpdate(booking.id, 'confirmed')}
                        >
                          Confirm
                        </Button>
                        <Button
                          variant="danger"
                          size="small"
                          onClick={() => handleStatusUpdate(booking.id, 'cancelled')}
                        >
                          Cancel
                        </Button>
                      </>
                    )}
                    {booking.status === 'confirmed' && (
                      <Button
                        size="small"
                        onClick={() => handleStatusUpdate(booking.id, 'completed')}
                      >
                        Mark Complete
                      </Button>
                    )}
                  </div>
                </Card.Body>
              </Card>
            ))}
          </div>
        )}

        {bookings.length === 0 && !loading && (
          <div className="text-center py-12">
            <div className="text-gray-400 text-6xl mb-4">📅</div>
            <h3 className="text-lg font-medium text-gray-900 mb-2">No bookings found</h3>
            <p className="text-gray-600">No advance bookings have been made yet</p>
          </div>
        )}
      </div>
    </div>
  );
};

export default AdminBookings;
