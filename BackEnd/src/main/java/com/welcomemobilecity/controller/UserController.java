package com.welcomemobilecity.controller;

import com.welcomemobilecity.entity.User;
import com.welcomemobilecity.service.AuthService;
import com.welcomemobilecity.service.ProductRequestService;
import com.welcomemobilecity.service.AdvanceBookingService;
import com.welcomemobilecity.service.RepairServiceService;
import com.welcomemobilecity.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
@CrossOrigin(origins = "*")
public class UserController {
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private ProductRequestService productRequestService;
    
    @Autowired
    private AdvanceBookingService advanceBookingService;
    
    @Autowired
    private RepairServiceService repairServiceService;
    
    @Autowired
    private NotificationService notificationService;
    
    @GetMapping("/dashboard")
    public ResponseEntity<?> getUserDashboard() {
        try {
            User currentUser = authService.getCurrentUser();
            
            Map<String, Object> dashboardData = new HashMap<>();
            
            // User's recent requests
            dashboardData.put("recentRequests", productRequestService.getUserRequests(currentUser));
            
            // User's recent bookings
            dashboardData.put("recentBookings", advanceBookingService.getUserBookings(currentUser));
            
            // User's recent repairs
            dashboardData.put("recentRepairs", repairServiceService.getUserRepairs(currentUser));
            
            // User's unread notifications
            dashboardData.put("unreadNotifications", notificationService.getUnreadNotifications(currentUser));
            
            return ResponseEntity.ok(dashboardData);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error fetching user dashboard: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/stats")
    public ResponseEntity<?> getUserStats() {
        try {
            User currentUser = authService.getCurrentUser();
            
            Map<String, Object> userStats = new HashMap<>();
            
            // Count user's requests by status
            Map<String, Object> requestStats = new HashMap<>();
            requestStats.put("totalRequests", productRequestService.getUserRequests(currentUser).size());
            userStats.put("requests", requestStats);
            
            // Count user's bookings by status
            Map<String, Object> bookingStats = new HashMap<>();
            bookingStats.put("totalBookings", advanceBookingService.getUserBookings(currentUser).size());
            userStats.put("bookings", bookingStats);
            
            // Count user's repairs by status
            Map<String, Object> repairStats = new HashMap<>();
            repairStats.put("totalRepairs", repairServiceService.getUserRepairs(currentUser).size());
            userStats.put("repairs", repairStats);
            
            // Count user's notifications
            Map<String, Object> notificationStats = new HashMap<>();
            notificationStats.put("unreadCount", notificationService.getUnreadNotifications(currentUser).size());
            userStats.put("notifications", notificationStats);
            
            return ResponseEntity.ok(userStats);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error fetching user stats: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
