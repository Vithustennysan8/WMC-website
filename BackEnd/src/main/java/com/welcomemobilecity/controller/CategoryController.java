package com.welcomemobilecity.controller;

import com.welcomemobilecity.entity.Category;
import com.welcomemobilecity.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/categories")
@CrossOrigin(origins = "*")
public class CategoryController {
    
    @Autowired
    private CategoryService categoryService;
    
    // Public endpoint - Get all active categories
    @GetMapping
    public ResponseEntity<List<Category>> getAllActiveCategories() {
        try {
            List<Category> categories = categoryService.getAllActiveCategories();
            return ResponseEntity.ok(categories);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Public endpoint - Get category by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getCategoryById(@PathVariable Long id) {
        try {
            Optional<Category> category = categoryService.getCategoryById(id);
            if (category.isPresent()) {
                return ResponseEntity.ok(category.get());
            } else {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Category not found");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error fetching category: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    // Admin endpoint - Get all categories (including inactive)
    @GetMapping("/admin/all")
    public ResponseEntity<List<Category>> getAllCategories() {
        try {
            List<Category> categories = categoryService.getAllCategories();
            return ResponseEntity.ok(categories);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Admin endpoint - Create new category
    @PostMapping("/admin")
    public ResponseEntity<?> createCategory(@Valid @RequestBody Category category) {
        try {
            Category createdCategory = categoryService.createCategory(category);
            return ResponseEntity.ok(createdCategory);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error creating category: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    // Admin endpoint - Update category
    @PutMapping("/admin/{id}")
    public ResponseEntity<?> updateCategory(@PathVariable Long id, @Valid @RequestBody Category category) {
        try {
            Category updatedCategory = categoryService.updateCategory(id, category);
            return ResponseEntity.ok(updatedCategory);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error updating category: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    // Admin endpoint - Delete category (soft delete)
    @DeleteMapping("/admin/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable Long id) {
        try {
            categoryService.deleteCategory(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Category deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error deleting category: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    // Admin endpoint - Toggle category status
    @PatchMapping("/admin/{id}/toggle-status")
    public ResponseEntity<?> toggleCategoryStatus(@PathVariable Long id) {
        try {
            Category category = categoryService.toggleCategoryStatus(id);
            return ResponseEntity.ok(category);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error toggling category status: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    // Admin endpoint - Update category sort order
    @PatchMapping("/admin/{id}/sort-order")
    public ResponseEntity<?> updateCategorySortOrder(@PathVariable Long id, @RequestBody Map<String, Integer> request) {
        try {
            Integer sortOrder = request.get("sortOrder");
            if (sortOrder == null) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Sort order is required");
                return ResponseEntity.badRequest().body(error);
            }
            
            Category category = categoryService.updateCategorySortOrder(id, sortOrder);
            return ResponseEntity.ok(category);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error updating sort order: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    // Admin endpoint - Get categories with product counts
    @GetMapping("/admin/with-counts")
    public ResponseEntity<List<Object[]>> getCategoryProductCounts() {
        try {
            List<Object[]> categoryCounts = categoryService.getCategoryProductCounts();
            return ResponseEntity.ok(categoryCounts);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Public endpoint - Check if category name exists
    @GetMapping("/check-name")
    public ResponseEntity<?> checkCategoryName(@RequestParam String name) {
        try {
            boolean exists = categoryService.categoryNameExists(name);
            Map<String, Object> response = new HashMap<>();
            response.put("exists", exists);
            response.put("name", name);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error checking category name: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
