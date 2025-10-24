import SockJS from 'sockjs-client';
import { Client } from '@stomp/stompjs';
import { notificationsAPI } from './api';
import { toast } from 'react-toastify';

// Global state for the notification service
let stompClient = null;
let isConnected = false;
let subscriptions = new Map();
let listeners = new Set();
let reconnectAttempts = 0;
const maxReconnectAttempts = 5;
const reconnectDelay = 3000;

const connect = (userEmail) => {
  if (isConnected || stompClient) {
    return Promise.resolve();
  }

  return new Promise((resolve, reject) => {
    try {
      const token = localStorage.getItem('token');
      if (!token) {
        console.log('No auth token found, skipping WebSocket connection');
        reject(new Error('No authentication token'));
        return;
      }

      stompClient = new Client({
        webSocketFactory: () => {
          const socket = new SockJS(`${process.env.REACT_APP_API_URL || 'http://192.168.181.83:8080/api'}/ws`);
          return socket;
        },
        debug: (str) => {
          // Only log in development
          if (process.env.NODE_ENV === 'development') {
            console.log('STOMP:', str);
          }
        },
        reconnectDelay: 10000, // Increased delay
        heartbeatIncoming: 4000,
        heartbeatOutgoing: 4000,
        connectionTimeout: 10000,
        // Add authentication headers
        connectHeaders: {
          Authorization: `Bearer ${token}`
        }
      });
      
      stompClient.onConnect = (frame) => {
        console.log('Connected to WebSocket:', frame);
        isConnected = true;
        reconnectAttempts = 0;
        
        // Subscribe to user-specific notifications
        subscribeToUserNotifications(userEmail);
        
        // Subscribe to general notifications
        subscribeToGeneralNotifications();
        
        resolve();
      };

      stompClient.onStompError = (error) => {
        console.error('WebSocket STOMP error:', error);
        isConnected = false;
        // Don't auto-reconnect on STOMP errors, let the user reconnect manually
      };

      stompClient.onWebSocketError = (error) => {
        console.error('WebSocket connection error:', error);
        isConnected = false;
        handleReconnection(userEmail);
      };

      stompClient.onWebSocketClose = (event) => {
        console.log('WebSocket closed:', event);
        isConnected = false;
        subscriptions.clear();
      };

      stompClient.activate();
      
    } catch (error) {
      console.error('Failed to create WebSocket connection:', error);
      reject(error);
    }
  });
};

const subscribeToUserNotifications = (userEmail) => {
  if (!isConnected || !userEmail) return;

  const subscription = stompClient.subscribe(`/user/${userEmail}/queue/notifications`, (message) => {
    try {
      const notification = JSON.parse(message.body);
      handleNotification(notification);
    } catch (error) {
      console.error('Error parsing notification message:', error);
    }
  });

  subscriptions.set('user-notifications', subscription);
};

const subscribeToGeneralNotifications = () => {
  if (!isConnected) return;

  const subscription = stompClient.subscribe('/topic/notifications', (message) => {
    try {
      const notification = JSON.parse(message.body);
      handleNotification(notification);
    } catch (error) {
      console.error('Error parsing general notification message:', error);
    }
  });

  subscriptions.set('general-notifications', subscription);
};

const handleNotification = (notification) => {
  console.log('Received notification:', notification);
  
  // Notify all listeners
  listeners.forEach(listener => {
    try {
      listener(notification);
    } catch (error) {
      console.error('Error in notification listener:', error);
    }
  });

  // Show toast notification
  showToastNotification(notification);
};

const showToastNotification = (notification) => {
  const toastOptions = {
    position: "top-right",
    autoClose: 5000,
    hideProgressBar: false,
    closeOnClick: true,
    pauseOnHover: true,
    draggable: true,
  };

  switch (notification.type) {
    case 'SUCCESS':
      toast.success(notification.message, toastOptions);
      break;
    case 'WARNING':
      toast.warning(notification.message, toastOptions);
      break;
    case 'ERROR':
      toast.error(notification.message, toastOptions);
      break;
    default:
      toast.info(notification.message, toastOptions);
  }
};

const addNotificationListener = (listener) => {
  listeners.add(listener);
  return () => listeners.delete(listener);
};

const handleReconnection = (userEmail) => {
  if (reconnectAttempts >= maxReconnectAttempts) {
    console.error('Max reconnection attempts reached');
    return;
  }

  reconnectAttempts++;
  console.log(`Attempting to reconnect... (${reconnectAttempts}/${maxReconnectAttempts})`);

  // Clean up existing connection
  if (stompClient) {
    stompClient.deactivate();
    stompClient = null;
  }
  isConnected = false;
  subscriptions.clear();

  setTimeout(() => {
    connect(userEmail).catch(error => {
      console.error('Reconnection failed:', error);
    });
  }, reconnectDelay * reconnectAttempts); // Exponential backoff
};

const disconnect = () => {
  if (stompClient) {
    subscriptions.forEach((subscription, key) => {
      subscription.unsubscribe();
    });
    subscriptions.clear();
    
    stompClient.deactivate();
    stompClient = null;
    console.log('Disconnected from WebSocket');
  }
  
  isConnected = false;
  listeners.clear();
  reconnectAttempts = 0;
};

// API methods
const getNotifications = async (params = {}) => {
  try {
    const response = await notificationsAPI.getAll(params);
    return response.data;
  } catch (error) {
    console.error('Error fetching notifications:', error);
    throw error;
  }
};

const getUserNotifications = async () => {
  try {
    const response = await notificationsAPI.getUserNotifications();
    return response.data;
  } catch (error) {
    console.error('Error fetching user notifications:', error);
    throw error;
  }
};

const getUnreadNotifications = async () => {
  try {
    const response = await notificationsAPI.getUnreadNotifications();
    return response.data;
  } catch (error) {
    console.error('Error fetching unread notifications:', error);
    throw error;
  }
};

const getUnreadCount = async () => {
  try {
    const response = await notificationsAPI.getUnreadCount();
    return response.data.unreadCount;
  } catch (error) {
    console.error('Error fetching unread count:', error);
    return 0;
  }
};

const markAsRead = async (notificationId) => {
  try {
    const response = await notificationsAPI.markAsRead(notificationId);
    return response.data;
  } catch (error) {
    console.error('Error marking notification as read:', error);
    throw error;
  }
};

const markAllAsRead = async () => {
  try {
    const response = await notificationsAPI.markAllAsRead();
    return response.data;
  } catch (error) {
    console.error('Error marking all notifications as read:', error);
    throw error;
  }
};

const createNotification = async (notificationData) => {
  try {
    const response = await notificationsAPI.create(notificationData);
    return response.data;
  } catch (error) {
    console.error('Error creating notification:', error);
    throw error;
  }
};

const deleteNotification = async (notificationId) => {
  try {
    const response = await notificationsAPI.delete(notificationId);
    return response.data;
  } catch (error) {
    console.error('Error deleting notification:', error);
    throw error;
  }
};

// Export the functional notification service
const notificationService = {
  connect,
  disconnect,
  addNotificationListener,
  getNotifications,
  getUserNotifications,
  getUnreadNotifications,
  getUnreadCount,
  markAsRead,
  markAllAsRead,
  createNotification,
  deleteNotification
};

export default notificationService;
