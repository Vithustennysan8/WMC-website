package com.welcomemobilecity.controller;

import com.welcomemobilecity.entity.RepairService;
import com.welcomemobilecity.entity.User;
import com.welcomemobilecity.service.RepairServiceService;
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
@RequestMapping("/repairs")
@CrossOrigin(origins = "*")
public class RepairServiceController {
    
    @Autowired
    private RepairServiceService repairServiceService;
    
    @Autowired
    private AuthService authService;
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllRepairs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        
        try {
            User currentUser = authService.getCurrentUser();
            Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<RepairService> repairs;
            
            if (currentUser.getRole() == User.Role.ADMIN) {
                // Admin can see all repairs
                if (status != null && !status.trim().isEmpty()) {
                    RepairService.Status repairStatus = RepairService.Status.valueOf(status.toUpperCase());
                    repairs = repairServiceService.getRepairsByStatus(repairStatus, pageable);
                } else {
                    repairs = repairServiceService.getAllRepairs(pageable);
                }
            } else {
                // Users can only see their own repairs
                repairs = repairServiceService.getUserRepairs(currentUser, pageable);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("repairs", repairs.getContent());
            response.put("currentPage", repairs.getNumber());
            response.put("totalItems", repairs.getTotalElements());
            response.put("totalPages", repairs.getTotalPages());
            response.put("hasNext", repairs.hasNext());
            response.put("hasPrevious", repairs.hasPrevious());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "Error fetching repairs: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/user")
    public ResponseEntity<List<RepairService>> getUserRepairs() {
        try {
            User currentUser = authService.getCurrentUser();
            List<RepairService> repairs = repairServiceService.getUserRepairs(currentUser);
            return ResponseEntity.ok(repairs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getRepairById(@PathVariable Long id) {
        try {
            RepairService repair = repairServiceService.getRepairById(id);
            User currentUser = authService.getCurrentUser();
            
            // Check if user can access this repair
            if (currentUser.getRole() != User.Role.ADMIN && !repair.getUser().getId().equals(currentUser.getId())) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Access denied");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
            }
            
            return ResponseEntity.ok(repair);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createRepair(@Valid @RequestBody RepairService repairData) {
        try {
            User currentUser = authService.getCurrentUser();
            RepairService repair = repairServiceService.createRepair(repairData, currentUser);
            return ResponseEntity.ok(repair);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error creating repair request: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateRepair(@PathVariable Long id, @Valid @RequestBody RepairService repairData) {
        try {
            User currentUser = authService.getCurrentUser();
            RepairService repair = repairServiceService.updateRepair(id, repairData, currentUser);
            return ResponseEntity.ok(repair);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateRepairStatus(@PathVariable Long id, @RequestBody Map<String, String> statusUpdate) {
        try {
            String status = statusUpdate.get("status");
            String adminNotes = statusUpdate.get("adminNotes");
            String estimatedCost = statusUpdate.get("estimatedCost");
            
            RepairService.Status repairStatus = RepairService.Status.valueOf(status.toUpperCase());
            RepairService repair = repairServiceService.updateRepairStatus(id, repairStatus, adminNotes, estimatedCost);
            
            return ResponseEntity.ok(repair);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRepair(@PathVariable Long id) {
        try {
            User currentUser = authService.getCurrentUser();
            repairServiceService.deleteRepair(id, currentUser);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Repair request deleted successfully");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getRepairStats() {
        try {
            User currentUser = authService.getCurrentUser();
            
            if (currentUser.getRole() != User.Role.ADMIN) {
                Map<String, Object> error = new HashMap<>();
                error.put("message", "Access denied");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
            }
            
            Map<String, Object> stats = repairServiceService.getRepairStats();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "Error fetching stats: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
