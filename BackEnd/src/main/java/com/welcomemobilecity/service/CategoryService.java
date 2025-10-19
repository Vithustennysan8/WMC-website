package com.welcomemobilecity.service;

import com.welcomemobilecity.entity.Category;
import com.welcomemobilecity.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CategoryService {
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    // Get all active categories for public use
    public List<Category> getAllActiveCategories() {
        return categoryRepository.findAllActiveOrderBySortOrderAndName();
    }
    
    // Get all categories (including inactive) for admin use
    public List<Category> getAllCategories() {
        return categoryRepository.findAllOrderBySortOrderAndName();
    }
    
    // Get category by ID
    public Optional<Category> getCategoryById(Long id) {
        return categoryRepository.findById(id);
    }
    
    // Get category by name
    public Optional<Category> getCategoryByName(String name) {
        return categoryRepository.findByNameIgnoreCase(name);
    }
    
    // Create new category
    public Category createCategory(Category category) {
        // Check if category name already exists
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(category.getName(), null)) {
            throw new RuntimeException("Category with name '" + category.getName() + "' already exists");
        }
        
        // Set default values
        if (category.getActive() == null) {
            category.setActive(true);
        }
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        
        return categoryRepository.save(category);
    }
    
    // Update existing category
    public Category updateCategory(Long id, Category categoryData) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));
        
        // Check if new name conflicts with existing categories
        if (!category.getName().equalsIgnoreCase(categoryData.getName()) && 
            categoryRepository.existsByNameIgnoreCaseAndIdNot(categoryData.getName(), id)) {
            throw new RuntimeException("Category with name '" + categoryData.getName() + "' already exists");
        }
        
        // Update fields
        category.setName(categoryData.getName());
        category.setDescription(categoryData.getDescription());
        category.setActive(categoryData.getActive());
        category.setSortOrder(categoryData.getSortOrder());
        
        return categoryRepository.save(category);
    }
    
    // Delete category (soft delete by setting active to false)
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));
        
        // Check if category has products
        if (category.getProducts() != null && !category.getProducts().isEmpty()) {
            throw new RuntimeException("Cannot delete category that has products. Please move or delete products first.");
        }
        
        // Soft delete by setting active to false
        category.setActive(false);
        categoryRepository.save(category);
    }
    
    // Hard delete category (only if no products exist)
    public void hardDeleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));
        
        // Check if category has products
        if (category.getProducts() != null && !category.getProducts().isEmpty()) {
            throw new RuntimeException("Cannot delete category that has products. Please move or delete products first.");
        }
        
        categoryRepository.delete(category);
    }
    
    // Toggle category active status
    public Category toggleCategoryStatus(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));
        
        category.setActive(!category.isActive());
        return categoryRepository.save(category);
    }
    
    // Update category sort order
    public Category updateCategorySortOrder(Long id, Integer sortOrder) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));
        
        category.setSortOrder(sortOrder);
        return categoryRepository.save(category);
    }
    
    // Get categories with product counts
    public List<Object[]> getCategoryProductCounts() {
        return categoryRepository.findCategoryProductCounts();
    }
    
    // Check if category name exists
    public boolean categoryNameExists(String name) {
        return categoryRepository.existsByNameIgnoreCaseAndIdNot(name, null);
    }
    
    // Check if category name exists for update
    public boolean categoryNameExistsForUpdate(String name, Long id) {
        return categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id);
    }
}
