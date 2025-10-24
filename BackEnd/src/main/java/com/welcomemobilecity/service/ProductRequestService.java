package com.welcomemobilecity.service;

import com.welcomemobilecity.dto.ProductRequestDto;
import com.welcomemobilecity.entity.Category;
import com.welcomemobilecity.entity.ProductRequest;
import com.welcomemobilecity.entity.User;
import com.welcomemobilecity.repository.CategoryRepository;
import com.welcomemobilecity.repository.ProductRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductRequestService {
    
    @Autowired
    private ProductRequestRepository productRequestRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private NotificationService notificationService;
    
    public Page<ProductRequest> getAllRequests(Pageable pageable) {
        return productRequestRepository.findAllByOrderByCreatedAtDesc(pageable);
    }
    
    public Page<ProductRequest> getRequestsByStatus(ProductRequest.Status status, Pageable pageable) {
        return productRequestRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
    }
    
    public Page<ProductRequest> getRequestsByCategory(Long categoryId, Pageable pageable) {
        try {
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new RuntimeException("Category not found with id: " + categoryId));
            return productRequestRepository.findByCategoryOrderByCreatedAtDesc(category, pageable);
        } catch (Exception e) {
            return Page.empty(pageable);
        }
    }
    
    public List<ProductRequest> getUserRequests(User user) {
        return productRequestRepository.findByUserOrderByCreatedAtDesc(user);
    }
    
    public Page<ProductRequest> getUserRequests(User user, Pageable pageable) {
        return productRequestRepository.findByUserOrderByCreatedAtDesc(user, pageable);
    }
    
    public ProductRequest getRequestById(Long id) {
        return productRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found with id: " + id));
    }
    
    public ProductRequest createRequest(ProductRequestDto requestDto, User user) {
        ProductRequest request = new ProductRequest();
        request.setProductName(requestDto.getProductName());
        
        // Get category by ID
        Category category = categoryRepository.findById(requestDto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + requestDto.getCategoryId()));
        request.setCategory(category);
        
        request.setDescription(requestDto.getDescription());
        request.setExpectedPrice(requestDto.getExpectedPrice());

        request.setUrgency(switch (requestDto.getUrgency()) {
            case "low" -> ProductRequest.Urgency.LOW;
            case "medium" -> ProductRequest.Urgency.MEDIUM;
            case "high" -> ProductRequest.Urgency.HIGH;
            default -> ProductRequest.Urgency.MEDIUM;
        });
        request.setUser(user);
        request.setStatus(ProductRequest.Status.PENDING);
        
        ProductRequest savedRequest = productRequestRepository.save(request);
        
        // Send notification to user
        notificationService.sendProductRequestNotification(user, "Created", requestDto.getProductName(), "PENDING");
        
        // Send notification to admins
        String details = String.format("Product: %s, Category: %s, Urgency: %s", 
                requestDto.getProductName(), category.getName(), requestDto.getUrgency());
        notificationService.sendAdminNotification("Product Request", "created", user, details);
        
        return savedRequest;
    }
    
    public ProductRequest updateRequest(Long id, ProductRequestDto requestDto, User user) {
        ProductRequest request = productRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found with id: " + id));
        
        // Check if user can update this request
        if (user.getRole() != User.Role.ADMIN && !request.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }
        
        // Only allow updates if status is PENDING
        if (request.getStatus() != ProductRequest.Status.PENDING && user.getRole() != User.Role.ADMIN) {
            throw new RuntimeException("Cannot update request that is not pending");
        }
        
        request.setProductName(requestDto.getProductName());
        
        // Get category by ID
        Category category = categoryRepository.findById(requestDto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + requestDto.getCategoryId()));
        request.setCategory(category);
        
        request.setDescription(requestDto.getDescription());
        request.setExpectedPrice(requestDto.getExpectedPrice());
        request.setUrgency(switch (requestDto.getUrgency()) {
            case "low" -> ProductRequest.Urgency.LOW;
            case "medium" -> ProductRequest.Urgency.MEDIUM;
            case "high" -> ProductRequest.Urgency.HIGH;
            default -> ProductRequest.Urgency.MEDIUM;
        });
        
        ProductRequest savedRequest = productRequestRepository.save(request);
        
        // Send notification to user
        notificationService.sendProductRequestNotification(user, "Updated", requestDto.getProductName(), request.getStatus().name());
        
        return savedRequest;
    }
    
    public ProductRequest updateRequestStatus(Long id, ProductRequest.Status status, String adminReply) {
        ProductRequest request = productRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found with id: " + id));
        
        request.setStatus(status);
        if (adminReply != null && !adminReply.trim().isEmpty()) {
            request.setAdminReply(adminReply);
        }
        
        ProductRequest savedRequest = productRequestRepository.save(request);
        
        // Send notification to user about status change
        notificationService.sendProductRequestNotification(request.getUser(), "Status Changed", 
                request.getProductName(), status.name());
        
        return savedRequest;
    }
    
    public void deleteRequest(Long id, User user) {
        ProductRequest request = productRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found with id: " + id));
        
        // Check if user can delete this request
        if (user.getRole() != User.Role.ADMIN && !request.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }
        
        // Only allow deletion if status is PENDING
        if (request.getStatus() != ProductRequest.Status.PENDING && user.getRole() != User.Role.ADMIN) {
            throw new RuntimeException("Cannot delete request that is not pending");
        }
        
        productRequestRepository.delete(request);
    }
    
    public Map<String, Object> getRequestStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalRequests = productRequestRepository.count();
        long pendingRequests = productRequestRepository.countByStatus(ProductRequest.Status.PENDING);
        long approvedRequests = productRequestRepository.countByStatus(ProductRequest.Status.APPROVED);
        long rejectedRequests = productRequestRepository.countByStatus(ProductRequest.Status.REJECTED);
        long inProgressRequests = productRequestRepository.countByStatus(ProductRequest.Status.IN_PROGRESS);
        long completedRequests = productRequestRepository.countByStatus(ProductRequest.Status.COMPLETED);
        
        stats.put("totalRequests", totalRequests);
        stats.put("pendingRequests", pendingRequests);
        stats.put("approvedRequests", approvedRequests);
        stats.put("rejectedRequests", rejectedRequests);
        stats.put("inProgressRequests", inProgressRequests);
        stats.put("completedRequests", completedRequests);
        
        return stats;
    }
}
