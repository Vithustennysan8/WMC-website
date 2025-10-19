package com.welcomemobilecity.service;

import com.welcomemobilecity.entity.Notification;
import com.welcomemobilecity.entity.User;
import com.welcomemobilecity.repository.NotificationRepository;
import com.welcomemobilecity.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
}
