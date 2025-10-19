package com.welcomemobilecity.repository;

import com.welcomemobilecity.entity.Notification;
import com.welcomemobilecity.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    List<Notification> findByUserOrderByCreatedAtDesc(User user);
    
    Page<Notification> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    
    Page<Notification> findAllByOrderByCreatedAtDesc(Pageable pageable);
    
    @Query("SELECT n FROM Notification n WHERE n.user = :user AND n.isRead = false ORDER BY n.createdAt DESC")
    List<Notification> findByUserAndIsReadFalseOrderByCreatedAtDesc(@Param("user") User user);
    
    @Query("SELECT n FROM Notification n WHERE n.type = :type ORDER BY n.createdAt DESC")
    Page<Notification> findByTypeOrderByCreatedAtDesc(@Param("type") Notification.Type type, Pageable pageable);
    
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.user = :user AND n.isRead = false")
    long countUnreadByUser(@Param("user") User user);
    
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.isRead = true")
    long countByIsReadTrue();
    
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.isRead = false")
    long countByIsReadFalse();
    
    @Query("SELECT n FROM Notification n WHERE n.targetUsers = :targetUsers OR n.targetUsers = 'ALL' ORDER BY n.createdAt DESC")
    List<Notification> findByTargetUsersOrderByCreatedAtDesc(@Param("targetUsers") Notification.TargetUsers targetUsers);
}
