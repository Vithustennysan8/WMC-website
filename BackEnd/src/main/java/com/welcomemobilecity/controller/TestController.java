package com.welcomemobilecity.controller;

import com.welcomemobilecity.entity.User;
import com.welcomemobilecity.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/test")
@CrossOrigin(origins = "*")
public class TestController {
    
    @Autowired
    private AuthService authService;
    
    @GetMapping("/public")
    public ResponseEntity<Map<String, String>> publicEndpoint() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "This is a public endpoint - no authentication required");
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/protected")
    public ResponseEntity<Map<String, Object>> protectedEndpoint() {
        try {
            User currentUser = authService.getCurrentUser();
            Map<String, Object> response = new HashMap<>();
            response.put("message", "This is a protected endpoint - authentication required");
            response.put("user", currentUser.getName());
            response.put("role", currentUser.getRole());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/admin")
    public ResponseEntity<Map<String, Object>> adminEndpoint() {
        try {
            User currentUser = authService.getCurrentUser();
            
            if (currentUser.getRole() != User.Role.ADMIN) {
                Map<String, Object> error = new HashMap<>();
                error.put("message", "Access denied - Admin role required");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "This is an admin endpoint - Admin role required");
            response.put("user", currentUser.getName());
            response.put("role", currentUser.getRole());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
