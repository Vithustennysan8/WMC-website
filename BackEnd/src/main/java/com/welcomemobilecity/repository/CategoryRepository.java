package com.welcomemobilecity.repository;

import com.welcomemobilecity.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    
    // Find all active categories ordered by sort order and name
    @Query("SELECT c FROM Category c WHERE c.active = true ORDER BY c.sortOrder ASC, c.name ASC")
    List<Category> findAllActiveOrderBySortOrderAndName();
    
    // Find all categories (including inactive) ordered by sort order and name
    @Query("SELECT c FROM Category c ORDER BY c.sortOrder ASC, c.name ASC")
    List<Category> findAllOrderBySortOrderAndName();
    
    // Find category by name (case insensitive)
    Optional<Category> findByNameIgnoreCase(String name);
    
    // Check if category name exists (excluding current category for updates)
    @Query("SELECT COUNT(c) > 0 FROM Category c WHERE LOWER(c.name) = LOWER(:name) AND (:id IS NULL OR c.id != :id)")
    boolean existsByNameIgnoreCaseAndIdNot(@Param("name") String name, @Param("id") Long id);
    
    // Find categories with products count
    @Query("SELECT c FROM Category c LEFT JOIN FETCH c.products p WHERE c.active = true ORDER BY c.sortOrder ASC, c.name ASC")
    List<Category> findAllActiveWithProducts();
    
    // Find categories by active status
    List<Category> findByActiveOrderBySortOrderAscNameAsc(Boolean active);
    
    // Count products in each category
    @Query("SELECT c.id, c.name, COUNT(p) FROM Category c LEFT JOIN c.products p WHERE c.active = true GROUP BY c.id, c.name ORDER BY c.sortOrder ASC, c.name ASC")
    List<Object[]> findCategoryProductCounts();
}
