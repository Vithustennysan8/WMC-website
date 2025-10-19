import React from 'react';
import { useAuth } from '../../context/AuthContext';

const AuthDebug = () => {
  const { isAuthenticated, user, role, loading } = useAuth();

  if (!isAuthenticated) {
    return null;
  }

  return (
    <div className="fixed bottom-4 right-4 bg-black bg-opacity-75 text-white p-4 rounded-lg text-xs max-w-xs z-50">
      <h3 className="font-bold mb-2">Auth Debug Info</h3>
      <div className="space-y-1">
        <div><strong>Authenticated:</strong> {isAuthenticated ? 'Yes' : 'No'}</div>
        <div><strong>Loading:</strong> {loading ? 'Yes' : 'No'}</div>
        <div><strong>User Name:</strong> {user?.name || 'N/A'}</div>
        <div><strong>User Email:</strong> {user?.email || 'N/A'}</div>
        <div><strong>User Role (raw):</strong> {user?.role || 'N/A'}</div>
        <div><strong>Normalized Role:</strong> {role || 'N/A'}</div>
        <div><strong>Is Admin:</strong> {role === 'admin' ? 'Yes' : 'No'}</div>
        <div><strong>Is User:</strong> {role === 'user' ? 'Yes' : 'No'}</div>
      </div>
    </div>
  );
};

export default AuthDebug;
