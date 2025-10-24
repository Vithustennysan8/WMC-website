package com.welcomemobilecity.service;

import com.welcomemobilecity.entity.RepairService;
import com.welcomemobilecity.entity.User;
import com.welcomemobilecity.repository.RepairServiceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RepairServiceService {
    
    @Autowired
    private RepairServiceRepository repairServiceRepository;
    
    @Autowired
    private NotificationService notificationService;
    
    public Page<RepairService> getAllRepairs(Pageable pageable) {
        return repairServiceRepository.findAllByOrderByCreatedAtDesc(pageable);
    }
    
    public Page<RepairService> getRepairsByStatus(RepairService.Status status, Pageable pageable) {
        return repairServiceRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
    }
    
    public List<RepairService> getUserRepairs(User user) {
        return repairServiceRepository.findByUserOrderByCreatedAtDesc(user);
    }
    
    public Page<RepairService> getUserRepairs(User user, Pageable pageable) {
        return repairServiceRepository.findByUserOrderByCreatedAtDesc(user, pageable);
    }
    
    public RepairService getRepairById(Long id) {
        return repairServiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Repair service not found with id: " + id));
    }
    
    public RepairService createRepair(RepairService repairData, User user) {
        RepairService repair = new RepairService();
        repair.setDeviceModel(repairData.getDeviceModel());
        repair.setIssue(repairData.getIssue());
        repair.setDescription(repairData.getDescription());
        repair.setContactNumber(repairData.getContactNumber());
        repair.setPreferredDate(repairData.getPreferredDate());
        repair.setUser(user);
        repair.setStatus(RepairService.Status.PENDING);
        
        RepairService savedRepair = repairServiceRepository.save(repair);
        
        // Send notification to user
        notificationService.sendRepairNotification(user, "Created", repairData.getDeviceModel(), "PENDING");
        
        // Send notification to admins
        String details = String.format("Device: %s, Issue: %s, Contact: %s", 
                repairData.getDeviceModel(), repairData.getIssue(), repairData.getContactNumber());
        notificationService.sendAdminNotification("Repair Service", "created", user, details);
        
        return savedRepair;
    }
    
    public RepairService updateRepair(Long id, RepairService repairData, User user) {
        RepairService repair = repairServiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Repair service not found with id: " + id));
        
        // Check if user can update this repair
        if (user.getRole() != User.Role.ADMIN && !repair.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }
        
        // Only allow updates if status is PENDING
        if (repair.getStatus() != RepairService.Status.PENDING && user.getRole() != User.Role.ADMIN) {
            throw new RuntimeException("Cannot update repair request that is not pending");
        }
        
        repair.setDeviceModel(repairData.getDeviceModel());
        repair.setIssue(repairData.getIssue());
        repair.setDescription(repairData.getDescription());
        repair.setContactNumber(repairData.getContactNumber());
        repair.setPreferredDate(repairData.getPreferredDate());
        
        RepairService savedRepair = repairServiceRepository.save(repair);
        
        // Send notification to user
        notificationService.sendRepairNotification(user, "Updated", repairData.getDeviceModel(), repair.getStatus().name());
        
        return savedRepair;
    }
    
    public RepairService updateRepairStatus(Long id, RepairService.Status status, String adminNotes, String estimatedCostStr) {
        RepairService repair = repairServiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Repair service not found with id: " + id));
        
        repair.setStatus(status);
        
        if (adminNotes != null && !adminNotes.trim().isEmpty()) {
            repair.setAdminNotes(adminNotes);
        }
        
        if (estimatedCostStr != null && !estimatedCostStr.trim().isEmpty()) {
            try {
                BigDecimal estimatedCost = new BigDecimal(estimatedCostStr);
                repair.setEstimatedCost(estimatedCost);
            } catch (NumberFormatException e) {
                throw new RuntimeException("Invalid estimated cost format");
            }
        }
        
        // Set completion date if status is COMPLETED
        if (status == RepairService.Status.COMPLETED) {
            repair.setCompletionDate(LocalDateTime.now());
        }
        
        RepairService savedRepair = repairServiceRepository.save(repair);
        
        // Send notification to user about status change
        notificationService.sendRepairNotification(repair.getUser(), "Status Changed", 
                repair.getDeviceModel(), status.name());
        
        return savedRepair;
    }
    
    public void deleteRepair(Long id, User user) {
        RepairService repair = repairServiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Repair service not found with id: " + id));
        
        // Check if user can delete this repair
        if (user.getRole() != User.Role.ADMIN && !repair.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }
        
        // Only allow deletion if status is PENDING
        if (repair.getStatus() != RepairService.Status.PENDING && user.getRole() != User.Role.ADMIN) {
            throw new RuntimeException("Cannot delete repair request that is not pending");
        }
        
        repairServiceRepository.delete(repair);
    }
    
    public Map<String, Object> getRepairStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalRepairs = repairServiceRepository.count();
        long pendingRepairs = repairServiceRepository.countByStatus(RepairService.Status.PENDING);
        long inProgressRepairs = repairServiceRepository.countByStatus(RepairService.Status.IN_PROGRESS);
        long completedRepairs = repairServiceRepository.countByStatus(RepairService.Status.COMPLETED);
        long cancelledRepairs = repairServiceRepository.countByStatus(RepairService.Status.CANCELLED);
        
        stats.put("totalRepairs", totalRepairs);
        stats.put("pendingRepairs", pendingRepairs);
        stats.put("inProgressRepairs", inProgressRepairs);
        stats.put("completedRepairs", completedRepairs);
        stats.put("cancelledRepairs", cancelledRepairs);
        
        return stats;
    }
}
