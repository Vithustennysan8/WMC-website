package com.welcomemobilecity.service;

import com.welcomemobilecity.dto.NotificationDto;
import com.welcomemobilecity.entity.Notification;
import com.welcomemobilecity.entity.User;
import com.welcomemobilecity.repository.NotificationRepository;
import com.welcomemobilecity.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class NotificationService {
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    public Page<Notification> getAllNotifications(Pageable pageable) {
        return notificationRepository.findAllByOrderByCreatedAtDesc(pageable);
    }
    
    public Page<Notification> getNotificationsByType(Notification.Type type, Pageable pageable) {
        return notificationRepository.findByTypeOrderByCreatedAtDesc(type, pageable);
    }
    
    public List<Notification> getUserNotifications(User user) {
        return notificationRepository.findByUserOrderByCreatedAtDesc(user);
    }
    
    public Page<Notification> getUserNotifications(User user, Pageable pageable) {
        return notificationRepository.findByUserOrderByCreatedAtDesc(user, pageable);
    }
    
    public List<Notification> getUnreadNotifications(User user) {
        return notificationRepository.findByUserAndIsReadFalseOrderByCreatedAtDesc(user);
    }
    
    public Notification getNotificationById(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found with id: " + id));
    }
    
    public Notification createNotification(Notification notificationData) {
        Notification notification = new Notification();
        notification.setTitle(notificationData.getTitle());
        notification.setMessage(notificationData.getMessage());
        notification.setType(notificationData.getType());
        notification.setTargetUsers(notificationData.getTargetUsers());
        notification.setUser(notificationData.getUser());
        
        // If target users is specified, send to all users of that type
        if (notificationData.getTargetUsers() != null && notificationData.getTargetUsers() != Notification.TargetUsers.ALL) {
            List<User> targetUsers = getTargetUsers(notificationData.getTargetUsers());
            notification.setRecipientCount(targetUsers.size());
            
            // Create individual notifications for each user
            for (User user : targetUsers) {
                Notification userNotification = new Notification();
                userNotification.setTitle(notificationData.getTitle());
                userNotification.setMessage(notificationData.getMessage());
                userNotification.setType(notificationData.getType());
                userNotification.setUser(user);
                userNotification.setRecipientCount(1);
                notificationRepository.save(userNotification);
            }
            
            return notification; // Return the template notification
        } else if (notificationData.getUser() != null) {
            // Single user notification
            notification.setRecipientCount(1);
            return notificationRepository.save(notification);
        } else {
            // Broadcast to all users
            List<User> allUsers = userRepository.findAll();
            notification.setRecipientCount(allUsers.size());
            
            // Create individual notifications for each user
            for (User user : allUsers) {
                Notification userNotification = new Notification();
                userNotification.setTitle(notificationData.getTitle());
                userNotification.setMessage(notificationData.getMessage());
                userNotification.setType(notificationData.getType());
                userNotification.setUser(user);
                userNotification.setRecipientCount(1);
                notificationRepository.save(userNotification);
            }
            
            return notification; // Return the template notification
        }
    }
    
    public Notification updateNotification(Long id, Notification notificationData) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found with id: " + id));
        
        notification.setTitle(notificationData.getTitle());
        notification.setMessage(notificationData.getMessage());
        notification.setType(notificationData.getType());
        
        return notificationRepository.save(notification);
    }
    
    public Notification markAsRead(Long id, User user) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found with id: " + id));
        
        // Check if user can access this notification
        if (user.getRole() != User.Role.ADMIN && 
            notification.getUser() != null && 
            !notification.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }
        
        notification.setIsRead(true);
        return notificationRepository.save(notification);
    }
    
    public void markAllAsRead(User user) {
        List<Notification> unreadNotifications = notificationRepository.findByUserAndIsReadFalseOrderByCreatedAtDesc(user);
        for (Notification notification : unreadNotifications) {
            notification.setIsRead(true);
            notificationRepository.save(notification);
        }
    }
    
    public void deleteNotification(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found with id: " + id));
        
        notificationRepository.delete(notification);
    }
    
    public Map<String, Object> getNotificationStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalNotifications = notificationRepository.count();
        long readNotifications = notificationRepository.countByIsReadTrue();
        long unreadNotifications = notificationRepository.countByIsReadFalse();
        
        stats.put("totalNotifications", totalNotifications);
        stats.put("readNotifications", readNotifications);
        stats.put("unreadNotifications", unreadNotifications);
        
        return stats;
    }
    
    private List<User> getTargetUsers(Notification.TargetUsers targetUsers) {
        switch (targetUsers) {
            case ALL:
                return userRepository.findAll();
            case ADMINS:
                return userRepository.findByRole(User.Role.ADMIN);
            case USERS:
                return userRepository.findByRole(User.Role.USER);
            default:
                return userRepository.findAll();
        }
    }
    
    // Enhanced notification methods for automatic notifications
    
    public void sendProductRequestNotification(User user, String action, String productName, String status) {
        String title = "Product Request " + action;
        String message = String.format("Your product request for '%s' has been %s. Status: %s", 
                productName, action.toLowerCase(), status);
        
        Notification notification = createNotificationForUser(user, title, message, 
                Notification.Type.INFO, "PRODUCT_REQUEST", action);
        
        sendWebSocketNotification(user, notification);
    }
    
    public void sendBookingNotification(User user, String action, String productName, String status) {
        String title = "Booking " + action;
        String message = String.format("Your booking for '%s' has been %s. Status: %s", 
                productName, action.toLowerCase(), status);
        
        Notification notification = createNotificationForUser(user, title, message, 
                Notification.Type.INFO, "BOOKING", action);
        
        sendWebSocketNotification(user, notification);
    }
    
    public void sendRepairNotification(User user, String action, String deviceModel, String status) {
        String title = "Repair Service " + action;
        String message = String.format("Your repair request for '%s' has been %s. Status: %s", 
                deviceModel, action.toLowerCase(), status);
        
        Notification notification = createNotificationForUser(user, title, message, 
                Notification.Type.INFO, "REPAIR", action);
        
        sendWebSocketNotification(user, notification);
    }
    
    public void sendAdminNotification(String entityType, String action, User user, String details) {
        List<User> admins = userRepository.findByRole(User.Role.ADMIN);
        
        String title = String.format("New %s %s", entityType, action);
        String message = String.format("User %s (%s) has %s a %s. %s", 
                user.getName(), user.getEmail(), action.toLowerCase(), entityType.toLowerCase(), details);
        
        for (User admin : admins) {
            Notification notification = createNotificationForUser(admin, title, message, 
                    Notification.Type.INFO, entityType, action);
            
            sendWebSocketNotification(admin, notification);
        }
    }
    
    private Notification createNotificationForUser(User user, String title, String message, 
            Notification.Type type, String entityType, String action) {
        Notification notification = new Notification();
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setUser(user);
        notification.setRecipientCount(1);
        notification.setIsRead(false);
        
        return notificationRepository.save(notification);
    }
    
    private void sendWebSocketNotification(User user, Notification notification) {
        try {
            NotificationDto notificationDto = NotificationDto.builder()
                    .id(notification.getId())
                    .title(notification.getTitle())
                    .message(notification.getMessage())
                    .type(notification.getType())
                    .isRead(notification.getIsRead())
                    .createdAt(notification.getCreatedAt())
                    .userId(user.getId())
                    .userName(user.getName())
                    .userEmail(user.getEmail())
                    .build();
            
            // Send to specific user
            messagingTemplate.convertAndSendToUser(
                    user.getEmail(), 
                    "/queue/notifications", 
                    notificationDto
            );
            
            // Also send to general notifications topic for real-time updates
            messagingTemplate.convertAndSend("/topic/notifications", notificationDto);
            
        } catch (Exception e) {
            // Log error but don't fail the main operation
            System.err.println("Failed to send WebSocket notification: " + e.getMessage());
        }
    }
    
    public long getUnreadNotificationCount(User user) {
        return notificationRepository.countUnreadByUser(user);
    }
    
    public NotificationDto convertToDto(Notification notification) {
        return NotificationDto.builder()
                .id(notification.getId())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .type(notification.getType())
                .targetUsers(notification.getTargetUsers())
                .recipientCount(notification.getRecipientCount())
                .isRead(notification.getIsRead())
                .createdAt(notification.getCreatedAt())
                .userId(notification.getUser() != null ? notification.getUser().getId() : null)
                .userName(notification.getUser() != null ? notification.getUser().getName() : null)
                .userEmail(notification.getUser() != null ? notification.getUser().getEmail() : null)
                .build();
    }
}
