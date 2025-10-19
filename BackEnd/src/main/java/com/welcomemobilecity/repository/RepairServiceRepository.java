package com.welcomemobilecity.repository;

import com.welcomemobilecity.entity.RepairService;
import com.welcomemobilecity.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface RepairServiceRepository extends JpaRepository<RepairService, Long> {
    
    List<RepairService> findByUserOrderByCreatedAtDesc(User user);
    
    Page<RepairService> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    
    Page<RepairService> findAllByOrderByCreatedAtDesc(Pageable pageable);
    
    @Query("SELECT rs FROM RepairService rs WHERE rs.status = :status ORDER BY rs.createdAt DESC")
    Page<RepairService> findByStatusOrderByCreatedAtDesc(@Param("status") RepairService.Status status, Pageable pageable);
    
    @Query("SELECT rs FROM RepairService rs WHERE rs.preferredDate = :date ORDER BY rs.createdAt DESC")
    List<RepairService> findByPreferredDateOrderByCreatedAtDesc(@Param("date") LocalDate date);
    
    @Query("SELECT COUNT(rs) FROM RepairService rs WHERE rs.status = :status")
    long countByStatus(@Param("status") RepairService.Status status);
    
    @Query("SELECT rs FROM RepairService rs WHERE rs.user = :user AND rs.status = :status ORDER BY rs.createdAt DESC")
    List<RepairService> findByUserAndStatusOrderByCreatedAtDesc(@Param("user") User user, 
                                                                @Param("status") RepairService.Status status);
}
