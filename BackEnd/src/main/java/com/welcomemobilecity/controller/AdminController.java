package com.welcomemobilecity.controller;

import com.welcomemobilecity.entity.User;
import com.welcomemobilecity.service.AuthService;
import com.welcomemobilecity.service.ProductService;
import com.welcomemobilecity.service.ProductRequestService;
import com.welcomemobilecity.service.AdvanceBookingService;
import com.welcomemobilecity.service.RepairServiceService;
import com.welcomemobilecity.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = "*")
public class AdminController {
    
    @Autowired
    private AuthService authService;
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private ProductRequestService productRequestService;
    
    @Autowired
    private AdvanceBookingService advanceBookingService;
    
    @Autowired
    private RepairServiceService repairServiceService;
    
    @Autowired
    private NotificationService notificationService;
    
    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboardStats() {
        try {
            User currentUser = authService.getCurrentUser();
            
            // Check if user is admin
            if (currentUser.getRole() != User.Role.ADMIN) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Access denied");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
            }
            
            Map<String, Object> dashboardStats = new HashMap<>();
            
            // Product stats
            Map<String, Object> productStats = new HashMap<>();
            productStats.put("totalProducts", productService.getAllProducts(null).getTotalElements());
            productStats.put("lowStockProducts", productService.getLowStockProducts().size());
            dashboardStats.put("products", productStats);
            
            // Request stats
            Map<String, Object> requestStats = productRequestService.getRequestStats();
            dashboardStats.put("requests", requestStats);
            
            // Booking stats
            Map<String, Object> bookingStats = advanceBookingService.getBookingStats();
            dashboardStats.put("bookings", bookingStats);
            
            // Repair stats
            Map<String, Object> repairStats = repairServiceService.getRepairStats();
            dashboardStats.put("repairs", repairStats);
            
            // Notification stats
            Map<String, Object> notificationStats = notificationService.getNotificationStats();
            dashboardStats.put("notifications", notificationStats);
            
            return ResponseEntity.ok(dashboardStats);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error fetching dashboard stats: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        try {
            User currentUser = authService.getCurrentUser();
            
            // Check if user is admin
            if (currentUser.getRole() != User.Role.ADMIN) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Access denied");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
            }
            
            // This would require a UserService to get all users
            // For now, return a placeholder
            Map<String, String> response = new HashMap<>();
            response.put("message", "User management functionality to be implemented");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error fetching users: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
