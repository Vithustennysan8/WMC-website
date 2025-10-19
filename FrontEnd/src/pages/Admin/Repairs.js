import React, { useState, useEffect } from 'react';
import { repairAPI } from '../../services/api';
import Card from '../../components/UI/Card';
import Button from '../../components/UI/Button';
import Badge from '../../components/UI/Badge';
import LoadingSpinner from '../../components/UI/LoadingSpinner';
import { toast } from 'react-toastify';

const AdminRepairs = () => {
  const [repairs, setRepairs] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchRepairs();
  }, []);

  const fetchRepairs = async () => {
    setLoading(true);
    try {
      const response = await repairAPI.getAll();
      console.log('Repairs API Response:', response.data);
      setRepairs(response.data.repairs || response.data || []);
    } catch (error) {
      toast.error('Failed to fetch repairs');
      console.error('Error fetching repairs:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleStatusUpdate = async (repairId, status) => {
    try {
      await repairAPI.updateStatus(repairId, status);
      toast.success(`Repair status updated to ${status} successfully!`);
      fetchRepairs();
    } catch (error) {
      toast.error('Failed to update repair status');
      console.error('Error updating repair:', error);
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

  return (
    <div className="min-h-screen bg-gray-50">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-gray-900 mb-2">Repair Services</h1>
          <p className="text-gray-600">Manage repair service requests</p>
        </div>

        {loading ? (
          <div className="flex justify-center py-12">
            <LoadingSpinner size="large" />
          </div>
        ) : (
          <div className="space-y-6">
            {repairs.map((repair) => (
              <Card key={repair.id}>
                <Card.Body>
                  <div className="flex justify-between items-start mb-4">
                    <div>
                      <h3 className="text-lg font-semibold text-gray-900 mb-1">
                        {repair.deviceModel}
                      </h3>
                      <p className="text-sm text-gray-600">
                        Requested by: {repair.user?.name} ({repair.user?.email})
                      </p>
                    </div>
                    {getStatusBadge(repair.status)}
                  </div>

                  <div className="grid grid-cols-1 md:grid-cols-3 gap-4 mb-4">
                    <div>
                      <span className="text-sm font-medium text-gray-700">Issue:</span>
                      <span className="ml-2 text-sm text-gray-600">{repair.issue}</span>
                    </div>
                    <div>
                      <span className="text-sm font-medium text-gray-700">Contact:</span>
                      <span className="ml-2 text-sm text-gray-600">{repair.contactNumber}</span>
                    </div>
                    <div>
                      <span className="text-sm font-medium text-gray-700">Preferred Date:</span>
                      <span className="ml-2 text-sm text-gray-600">{formatDate(repair.preferredDate)}</span>
                    </div>
                  </div>

                  <div className="mb-4">
                    <span className="text-sm font-medium text-gray-700">Description:</span>
                    <p className="text-sm text-gray-600 mt-1">{repair.description}</p>
                  </div>

                  {repair.estimatedCost && (
                    <div className="mb-4">
                      <span className="text-sm font-medium text-gray-700">Estimated Cost:</span>
                      <span className="ml-2 text-sm text-gray-600">${repair.estimatedCost}</span>
                    </div>
                  )}

                  {repair.adminNotes && (
                    <div className="mb-4 p-3 bg-blue-50 rounded-lg">
                      <span className="text-sm font-medium text-blue-900">Admin Notes:</span>
                      <p className="text-sm text-blue-800 mt-1">{repair.adminNotes}</p>
                    </div>
                  )}

                  <div className="flex flex-wrap gap-2">
                    {repair.status === 'pending' && (
                      <>
                        <Button
                          size="small"
                          onClick={() => handleStatusUpdate(repair.id, 'in-progress')}
                        >
                          Start Repair
                        </Button>
                        <Button
                          variant="danger"
                          size="small"
                          onClick={() => handleStatusUpdate(repair.id, 'cancelled')}
                        >
                          Cancel
                        </Button>
                      </>
                    )}
                    {repair.status === 'in-progress' && (
                      <Button
                        size="small"
                        onClick={() => handleStatusUpdate(repair.id, 'completed')}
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

        {repairs.length === 0 && !loading && (
          <div className="text-center py-12">
            <div className="text-gray-400 text-6xl mb-4">🔧</div>
            <h3 className="text-lg font-medium text-gray-900 mb-2">No repairs found</h3>
            <p className="text-gray-600">No repair requests have been submitted yet</p>
          </div>
        )}
      </div>
    </div>
  );
};

export default AdminRepairs;
