package com.welcomemobilecity.controller;

import com.welcomemobilecity.dto.AdvanceBookingDto;
import com.welcomemobilecity.dto.AdvanceBookingResponseDTO;
import com.welcomemobilecity.dto.Mapper;
import com.welcomemobilecity.entity.AdvanceBooking;
import com.welcomemobilecity.entity.User;
import com.welcomemobilecity.service.AdvanceBookingService;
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
@RequestMapping("/bookings")
@CrossOrigin(origins = "*")
public class AdvanceBookingController {
    
    @Autowired
    private AdvanceBookingService advanceBookingService;
    
    @Autowired
    private AuthService authService;
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        
        try {
            User currentUser = authService.getCurrentUser();
            Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<AdvanceBooking> bookings;
            
            if (currentUser.getRole() == User.Role.ADMIN) {
                // Admin can see all bookings
                if (status != null && !status.trim().isEmpty()) {
                    AdvanceBooking.Status bookingStatus = AdvanceBooking.Status.valueOf(status.toUpperCase());
                    bookings = advanceBookingService.getBookingsByStatus(bookingStatus, pageable);
                } else {
                    bookings = advanceBookingService.getAllBookings(pageable);
                }
            } else {
                // Users can only see their own bookings
                bookings = advanceBookingService.getUserBookings(currentUser, pageable);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("bookings", bookings.getContent().stream().map(Mapper::toDTO));
            response.put("currentPage", bookings.getNumber());
            response.put("totalItems", bookings.getTotalElements());
            response.put("totalPages", bookings.getTotalPages());
            response.put("hasNext", bookings.hasNext());
            response.put("hasPrevious", bookings.hasPrevious());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "Error fetching bookings: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/user")
    public ResponseEntity<List<AdvanceBookingResponseDTO>> getUserBookings() {
        try {
            User currentUser = authService.getCurrentUser();
            List<AdvanceBookingResponseDTO> bookings = advanceBookingService.getUserBookings(currentUser)
                    .stream().map(Mapper::toDTO).toList();
            return ResponseEntity.ok(bookings);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getBookingById(@PathVariable Long id) {
        try {
            AdvanceBooking booking = advanceBookingService.getBookingById(id);
            User currentUser = authService.getCurrentUser();
            
            // Check if user can access this booking
            if (currentUser.getRole() != User.Role.ADMIN && !booking.getUser().getId().equals(currentUser.getId())) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Access denied");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
            }
            
            return ResponseEntity.ok(booking);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createBooking(@Valid @RequestBody AdvanceBookingDto bookingDto) {
        try {
            User currentUser = authService.getCurrentUser();
            AdvanceBookingResponseDTO booking = advanceBookingService.createBooking(bookingDto, currentUser);
            return ResponseEntity.ok(booking);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error creating booking: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateBooking(@PathVariable Long id, @Valid @RequestBody AdvanceBooking bookingData) {
        try {
            User currentUser = authService.getCurrentUser();
            AdvanceBooking booking = advanceBookingService.updateBooking(id, bookingData, currentUser);
            return ResponseEntity.ok(booking);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateBookingStatus(@PathVariable Long id, @RequestBody Map<String, String> statusUpdate) {
        try {
            String status = statusUpdate.get("status");
            String adminNotes = statusUpdate.get("adminNotes");
            
            AdvanceBooking.Status bookingStatus = AdvanceBooking.Status.valueOf(status.toUpperCase());
            AdvanceBooking booking = advanceBookingService.updateBookingStatus(id, bookingStatus, adminNotes);
            
            return ResponseEntity.ok(booking);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBooking(@PathVariable Long id) {
        try {
            User currentUser = authService.getCurrentUser();
            advanceBookingService.deleteBooking(id, currentUser);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Booking deleted successfully");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getBookingStats() {
        try {
            User currentUser = authService.getCurrentUser();
            
            if (currentUser.getRole() != User.Role.ADMIN) {
                Map<String, Object> error = new HashMap<>();
                error.put("message", "Access denied");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
            }
            
            Map<String, Object> stats = advanceBookingService.getBookingStats();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "Error fetching stats: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
