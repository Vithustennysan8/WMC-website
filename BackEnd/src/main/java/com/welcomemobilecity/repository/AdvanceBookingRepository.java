package com.welcomemobilecity.repository;

import com.welcomemobilecity.entity.AdvanceBooking;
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
public interface AdvanceBookingRepository extends JpaRepository<AdvanceBooking, Long> {
    
    List<AdvanceBooking> findByUserOrderByCreatedAtDesc(User user);
    
    Page<AdvanceBooking> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    
    Page<AdvanceBooking> findAllByOrderByCreatedAtDesc(Pageable pageable);
    
    @Query("SELECT ab FROM AdvanceBooking ab WHERE ab.status = :status ORDER BY ab.createdAt DESC")
    Page<AdvanceBooking> findByStatusOrderByCreatedAtDesc(@Param("status") AdvanceBooking.Status status, Pageable pageable);
    
    @Query("SELECT ab FROM AdvanceBooking ab WHERE ab.preferredDate = :date ORDER BY ab.createdAt DESC")
    List<AdvanceBooking> findByPreferredDateOrderByCreatedAtDesc(@Param("date") LocalDate date);
    
    @Query("SELECT COUNT(ab) FROM AdvanceBooking ab WHERE ab.status = :status")
    long countByStatus(@Param("status") AdvanceBooking.Status status);
    
    @Query("SELECT ab FROM AdvanceBooking ab WHERE ab.user = :user AND ab.status = :status ORDER BY ab.createdAt DESC")
    List<AdvanceBooking> findByUserAndStatusOrderByCreatedAtDesc(@Param("user") User user, 
                                                                 @Param("status") AdvanceBooking.Status status);
}
