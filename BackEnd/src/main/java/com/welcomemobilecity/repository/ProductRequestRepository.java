package com.welcomemobilecity.repository;

import com.welcomemobilecity.entity.Category;
import com.welcomemobilecity.entity.ProductRequest;
import com.welcomemobilecity.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRequestRepository extends JpaRepository<ProductRequest, Long> {
    
    List<ProductRequest> findByUserOrderByCreatedAtDesc(User user);
    
    Page<ProductRequest> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    
    Page<ProductRequest> findAllByOrderByCreatedAtDesc(Pageable pageable);
    
    @Query("SELECT pr FROM ProductRequest pr WHERE pr.status = :status ORDER BY pr.createdAt DESC")
    Page<ProductRequest> findByStatusOrderByCreatedAtDesc(@Param("status") ProductRequest.Status status, Pageable pageable);
    
    @Query("SELECT pr FROM ProductRequest pr WHERE pr.category = :category ORDER BY pr.createdAt DESC")
    Page<ProductRequest> findByCategoryOrderByCreatedAtDesc(@Param("category") Category category, Pageable pageable);
    
    @Query("SELECT COUNT(pr) FROM ProductRequest pr WHERE pr.status = :status")
    long countByStatus(@Param("status") ProductRequest.Status status);
    
    @Query("SELECT pr FROM ProductRequest pr WHERE pr.user = :user AND pr.status = :status ORDER BY pr.createdAt DESC")
    List<ProductRequest> findByUserAndStatusOrderByCreatedAtDesc(@Param("user") User user, 
                                                                 @Param("status") ProductRequest.Status status);
}
