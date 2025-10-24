package com.welcomemobilecity.service;

import com.welcomemobilecity.dto.AdvanceBookingDto;
import com.welcomemobilecity.dto.AdvanceBookingResponseDTO;
import com.welcomemobilecity.dto.Mapper;
import com.welcomemobilecity.dto.ProductResponseDTO;
import com.welcomemobilecity.entity.AdvanceBooking;
import com.welcomemobilecity.entity.Product;
import com.welcomemobilecity.entity.User;
import com.welcomemobilecity.repository.AdvanceBookingRepository;
import com.welcomemobilecity.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdvanceBookingService {
    
    @Autowired
    private AdvanceBookingRepository advanceBookingRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private NotificationService notificationService;
    
    public Page<AdvanceBooking> getAllBookings(Pageable pageable) {
        return advanceBookingRepository.findAllByOrderByCreatedAtDesc(pageable);
    }
    
    public Page<AdvanceBooking> getBookingsByStatus(AdvanceBooking.Status status, Pageable pageable) {
        return advanceBookingRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
    }
    
    public List<AdvanceBooking> getUserBookings(User user) {
        return advanceBookingRepository.findByUserOrderByCreatedAtDesc(user);
    }
    
    public Page<AdvanceBooking> getUserBookings(User user, Pageable pageable) {
        return advanceBookingRepository.findByUserOrderByCreatedAtDesc(user, pageable);
    }
    
    public AdvanceBooking getBookingById(Long id) {
        return advanceBookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + id));
    }
    
    public AdvanceBookingResponseDTO createBooking(AdvanceBookingDto bookingDto, User user) {
        // Validate product exists and is active
        Product product = productRepository.findById(bookingDto.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!product.getActive()) {
            throw new RuntimeException("Product is not available");
        }
        // Check if requested quantity is available
        if (bookingDto.getQuantity() > product.getQuantity()) {
            throw new RuntimeException("Requested quantity exceeds available stock");
        }
        
        // Calculate total amount
        BigDecimal totalAmount = product.getPrice().multiply(BigDecimal.valueOf(bookingDto.getQuantity()));
        
        AdvanceBooking booking = new AdvanceBooking();
        booking.setProduct(product);
        booking.setUser(user);
        booking.setQuantity(bookingDto.getQuantity());
        booking.setTotalAmount(totalAmount);
        booking.setPreferredDate(bookingDto.getPreferredDate());
        booking.setNotes(bookingDto.getNotes());
        booking.setStatus(AdvanceBooking.Status.PENDING);
        
        advanceBookingRepository.save(booking);

        // Send notification to user
        notificationService.sendBookingNotification(user, "Created", booking.getProduct().getName(), "PENDING");
        
        // Send notification to admins
        String details = String.format("Product: %s, Quantity: %d, Total Amount: %s", 
                booking.getProduct().getName(), booking.getQuantity(), booking.getTotalAmount());
        notificationService.sendAdminNotification("Booking", "created", user, details);

        return AdvanceBookingResponseDTO.builder()
                .id(booking.getId())
                .product(booking.getProduct().getName())
                .totalAmount(booking.getTotalAmount())
                .quantity(booking.getQuantity())
                .status(booking.getStatus().name())
                .preferredDate(booking.getPreferredDate())
                .build();
    }
    
    public AdvanceBooking updateBooking(Long id, AdvanceBooking bookingData, User user) {
        AdvanceBooking booking = advanceBookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + id));
        
        // Check if user can update this booking
        if (user.getRole() != User.Role.ADMIN && !booking.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }
        
        // Only allow updates if status is PENDING
        if (booking.getStatus() != AdvanceBooking.Status.PENDING && user.getRole() != User.Role.ADMIN) {
            throw new RuntimeException("Cannot update booking that is not pending");
        }
        
        // Update booking details
        booking.setQuantity(bookingData.getQuantity());
        booking.setPreferredDate(bookingData.getPreferredDate());
        booking.setNotes(bookingData.getNotes());
        
        // Recalculate total amount if quantity changed
        if (!booking.getQuantity().equals(bookingData.getQuantity())) {
            BigDecimal totalAmount = booking.getProduct().getPrice().multiply(BigDecimal.valueOf(bookingData.getQuantity()));
            booking.setTotalAmount(totalAmount);
        }
        
        AdvanceBooking savedBooking = advanceBookingRepository.save(booking);
        
        // Send notification to user
        notificationService.sendBookingNotification(user, "Updated", booking.getProduct().getName(), booking.getStatus().name());
        
        return savedBooking;
    }
    
    public AdvanceBooking updateBookingStatus(Long id, AdvanceBooking.Status status, String adminNotes) {
        AdvanceBooking booking = advanceBookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + id));
        
        booking.setStatus(status);
        if (adminNotes != null && !adminNotes.trim().isEmpty()) {
            booking.setAdminNotes(adminNotes);
        }
        
        // If booking is confirmed, reduce product quantity
        if (status == AdvanceBooking.Status.CONFIRMED) {
            Product product = booking.getProduct();
            int newQuantity = product.getQuantity() - booking.getQuantity();
            if (newQuantity < 0) {
                throw new RuntimeException("Insufficient stock to confirm booking");
            }
            product.setQuantity(newQuantity);
            productRepository.save(product);
        }
        
        AdvanceBooking savedBooking = advanceBookingRepository.save(booking);
        
        // Send notification to user about status change
        notificationService.sendBookingNotification(booking.getUser(), "Status Changed", 
                booking.getProduct().getName(), status.name());
        
        return savedBooking;
    }
    
    public void deleteBooking(Long id, User user) {
        AdvanceBooking booking = advanceBookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + id));
        
        // Check if user can delete this booking
        if (user.getRole() != User.Role.ADMIN && !booking.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }
        
        // Only allow deletion if status is PENDING
        if (booking.getStatus() != AdvanceBooking.Status.PENDING && user.getRole() != User.Role.ADMIN) {
            throw new RuntimeException("Cannot delete booking that is not pending");
        }
        
        advanceBookingRepository.delete(booking);
    }
    
    public Map<String, Object> getBookingStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalBookings = advanceBookingRepository.count();
        long pendingBookings = advanceBookingRepository.countByStatus(AdvanceBooking.Status.PENDING);
        long confirmedBookings = advanceBookingRepository.countByStatus(AdvanceBooking.Status.CONFIRMED);
        long cancelledBookings = advanceBookingRepository.countByStatus(AdvanceBooking.Status.CANCELLED);
        long completedBookings = advanceBookingRepository.countByStatus(AdvanceBooking.Status.COMPLETED);
        
        stats.put("totalBookings", totalBookings);
        stats.put("pendingBookings", pendingBookings);
        stats.put("confirmedBookings", confirmedBookings);
        stats.put("cancelledBookings", cancelledBookings);
        stats.put("completedBookings", completedBookings);
        
        return stats;
    }
}
