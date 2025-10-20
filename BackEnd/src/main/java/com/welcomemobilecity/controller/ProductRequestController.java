package com.welcomemobilecity.controller;

import com.welcomemobilecity.dto.Mapper;
import com.welcomemobilecity.dto.ProductRequestDto;
import com.welcomemobilecity.dto.ProductRequestResponseDTO;
import com.welcomemobilecity.entity.ProductRequest;
import com.welcomemobilecity.entity.User;
import com.welcomemobilecity.service.ProductRequestService;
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
@RequestMapping("/requests")
@CrossOrigin(origins = "*")
public class ProductRequestController {
    
    @Autowired
    private ProductRequestService productRequestService;
    
    @Autowired
    private AuthService authService;
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllRequests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String category) {
        
        try {
            User currentUser = authService.getCurrentUser();
            Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<ProductRequest> requests;
            
            if (currentUser.getRole() == User.Role.ADMIN) {
                // Admin can see all requests
                if (status != null && !status.trim().isEmpty()) {
                    ProductRequest.Status requestStatus = ProductRequest.Status.valueOf(status.toUpperCase());
                    requests = productRequestService.getRequestsByStatus(requestStatus, pageable);
                } else if (category != null && !category.trim().isEmpty()) {
                    try {
                        Long categoryId = Long.parseLong(category);
                        requests = productRequestService.getRequestsByCategory(categoryId, pageable);
                    } catch (NumberFormatException e) {
                        requests = productRequestService.getAllRequests(pageable);
                    }
                } else {
                    requests = productRequestService.getAllRequests(pageable);
                }
            } else {
                // Users can only see their own requests
                requests = productRequestService.getUserRequests(currentUser, pageable);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("requests", requests.getContent().stream().map(Mapper::toDTO));
            response.put("currentPage", requests.getNumber());
            response.put("totalItems", requests.getTotalElements());
            response.put("totalPages", requests.getTotalPages());
            response.put("hasNext", requests.hasNext());
            response.put("hasPrevious", requests.hasPrevious());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "Error fetching requests: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/user")
    public ResponseEntity<List<ProductRequestResponseDTO>> getUserRequests() {
        try {
            User currentUser = authService.getCurrentUser();
            List<ProductRequestResponseDTO> requests = productRequestService.getUserRequests(currentUser).stream()
                    .map(Mapper::toDTO).toList();
            return ResponseEntity.ok(requests);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getRequestById(@PathVariable Long id) {
        try {
            ProductRequest request = productRequestService.getRequestById(id);
            User currentUser = authService.getCurrentUser();
            
            // Check if user can access this request
            if (currentUser.getRole() != User.Role.ADMIN && !request.getUser().getId().equals(currentUser.getId())) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Access denied");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
            }
            
            return ResponseEntity.ok(request);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createRequest(@Valid @RequestBody ProductRequestDto requestDto) {
        try {
            User currentUser = authService.getCurrentUser();
            ProductRequest request = productRequestService.createRequest(requestDto, currentUser);
            return ResponseEntity.ok(request);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error creating request: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateRequest(@PathVariable Long id, @Valid @RequestBody ProductRequestDto requestDto) {
        try {
            User currentUser = authService.getCurrentUser();
            ProductRequest request = productRequestService.updateRequest(id, requestDto, currentUser);
            return ResponseEntity.ok(request);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateRequestStatus(@PathVariable Long id, @RequestBody Map<String, String> statusUpdate) {
        try {
            String status = statusUpdate.get("status");
            String adminReply = statusUpdate.get("adminReply");
            
            ProductRequest.Status requestStatus = ProductRequest.Status.valueOf(status.toUpperCase());
            ProductRequest request = productRequestService.updateRequestStatus(id, requestStatus, adminReply);
            
            return ResponseEntity.ok(request);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRequest(@PathVariable Long id) {
        try {
            User currentUser = authService.getCurrentUser();
            productRequestService.deleteRequest(id, currentUser);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Request deleted successfully");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getRequestStats() {
        try {
            User currentUser = authService.getCurrentUser();
            
            if (currentUser.getRole() != User.Role.ADMIN) {
                Map<String, Object> error = new HashMap<>();
                error.put("message", "Access denied");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
            }
            
            Map<String, Object> stats = productRequestService.getRequestStats();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "Error fetching stats: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
