package com.welcomemobilecity.controller;

import com.welcomemobilecity.dto.NotificationDto;
import com.welcomemobilecity.entity.Notification;
import com.welcomemobilecity.entity.User;
import com.welcomemobilecity.service.NotificationService;
import com.welcomemobilecity.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {
    
    @Autowired
    private NotificationService notificationService;
    
    @Autowired
    private AuthService authService;
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String type) {
        
        try {
            User currentUser = authService.getCurrentUser();
            Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<Notification> notifications;
            
            if (currentUser.getRole() == User.Role.ADMIN) {
                // Admin can see all notifications
                if (type != null && !type.trim().isEmpty()) {
                    Notification.Type notificationType = Notification.Type.valueOf(type.toUpperCase());
                    notifications = notificationService.getNotificationsByType(notificationType, pageable);
                } else {
                    notifications = notificationService.getAllNotifications(pageable);
                }
            } else {
                // Users can only see their own notifications
                notifications = notificationService.getUserNotifications(currentUser, pageable);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("notifications", notifications.getContent());
            response.put("currentPage", notifications.getNumber());
            response.put("totalItems", notifications.getTotalElements());
            response.put("totalPages", notifications.getTotalPages());
            response.put("hasNext", notifications.hasNext());
            response.put("hasPrevious", notifications.hasPrevious());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "Error fetching notifications: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/user")
    public ResponseEntity<List<Notification>> getUserNotifications() {
        try {
            User currentUser = authService.getCurrentUser();
            List<Notification> notifications = notificationService.getUserNotifications(currentUser);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/unread")
    public ResponseEntity<List<Notification>> getUnreadNotifications() {
        try {
            User currentUser = authService.getCurrentUser();
            List<Notification> notifications = notificationService.getUnreadNotifications(currentUser);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/unread/count")
    public ResponseEntity<Map<String, Object>> getUnreadNotificationCount() {
        try {
            User currentUser = authService.getCurrentUser();
            long count = notificationService.getUnreadNotificationCount(currentUser);
            
            Map<String, Object> response = new HashMap<>();
            response.put("unreadCount", count);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "Error fetching unread count: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getNotificationById(@PathVariable Long id) {
        try {
            Notification notification = notificationService.getNotificationById(id);
            User currentUser = authService.getCurrentUser();
            
            // Check if user can access this notification
            if (currentUser.getRole() != User.Role.ADMIN && 
                notification.getUser() != null && 
                !notification.getUser().getId().equals(currentUser.getId())) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Access denied");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
            }
            
            return ResponseEntity.ok(notification);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createNotification(@Valid @RequestBody Notification notificationData) {
        try {
            User currentUser = authService.getCurrentUser();
            
            // Only admin can create notifications
            if (currentUser.getRole() != User.Role.ADMIN) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Access denied");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
            }
            
            Notification notification = notificationService.createNotification(notificationData);
            return ResponseEntity.ok(notification);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error creating notification: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateNotification(@PathVariable Long id, @Valid @RequestBody Notification notificationData) {
        try {
            User currentUser = authService.getCurrentUser();
            
            // Only admin can update notifications
            if (currentUser.getRole() != User.Role.ADMIN) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Access denied");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
            }
            
            Notification notification = notificationService.updateNotification(id, notificationData);
            return ResponseEntity.ok(notification);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PatchMapping("/{id}/read")
    public ResponseEntity<?> markAsRead(@PathVariable Long id) {
        try {
            User currentUser = authService.getCurrentUser();
            Notification notification = notificationService.markAsRead(id, currentUser);
            return ResponseEntity.ok(notification);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PatchMapping("/read-all")
    public ResponseEntity<?> markAllAsRead() {
        try {
            User currentUser = authService.getCurrentUser();
            notificationService.markAllAsRead(currentUser);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "All notifications marked as read");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error marking notifications as read: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteNotification(@PathVariable Long id) {
        try {
            User currentUser = authService.getCurrentUser();
            
            // Only admin can delete notifications
            if (currentUser.getRole() != User.Role.ADMIN) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Access denied");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
            }
            
            notificationService.deleteNotification(id);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Notification deleted successfully");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getNotificationStats() {
        try {
            User currentUser = authService.getCurrentUser();
            
            if (currentUser.getRole() != User.Role.ADMIN) {
                Map<String, Object> error = new HashMap<>();
                error.put("message", "Access denied");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
            }
            
            Map<String, Object> stats = notificationService.getNotificationStats();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "Error fetching stats: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
