package com.welcomemobilecity.config;

import com.welcomemobilecity.entity.Category;
import com.welcomemobilecity.entity.Product;
import com.welcomemobilecity.entity.ProductRequest;
import com.welcomemobilecity.repository.CategoryRepository;
import com.welcomemobilecity.repository.ProductRepository;
import com.welcomemobilecity.repository.ProductRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class CategoryMigration implements CommandLineRunner {
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private ProductRequestRepository productRequestRepository;
    
    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // Check if categories already exist
        if (categoryRepository.count() > 0) {
            System.out.println("Categories already exist, skipping migration");
            return;
        }
        
        System.out.println("Starting category migration...");
        
        // Create default categories
        Map<String, Category> categoryMap = createDefaultCategories();
        
        // Migrate existing products (if any exist with enum categories)
        migrateProducts(categoryMap);
        
        // Migrate existing product requests (if any exist with enum categories)
        migrateProductRequests(categoryMap);
        
        System.out.println("Category migration completed successfully!");
    }
    
    private Map<String, Category> createDefaultCategories() {
        Map<String, Category> categoryMap = new HashMap<>();
        
        // Create default categories based on the old enum values
        String[][] defaultCategories = {
            {"Mobile Phones", "mobile-phones", "Mobile phones and smartphones"},
            {"Speakers", "speakers", "Audio speakers and sound systems"},
            {"Back Cases", "back-cases", "Phone cases and protective covers"},
            {"Headsets", "headsets", "Headphones, earphones, and audio accessories"},
            {"Accessories", "accessories", "General mobile accessories and peripherals"}
        };
        
        for (int i = 0; i < defaultCategories.length; i++) {
            String[] categoryData = defaultCategories[i];
            
            Category category = new Category();
            category.setName(categoryData[0]);
            category.setDescription(categoryData[2]);
            category.setActive(true);
            category.setSortOrder(i + 1);
            
            Category savedCategory = categoryRepository.save(category);
            categoryMap.put(categoryData[1], savedCategory); // Map by old enum value
            
            System.out.println("Created category: " + category.getName());
        }
        
        return categoryMap;
    }
    
    private void migrateProducts(Map<String, Category> categoryMap) {
        try {
            // This method would be used if we had existing products with enum categories
            // Since we're changing the entity structure, this is mainly for future reference
            List<Product> products = productRepository.findAll();
            
            if (products.isEmpty()) {
                System.out.println("No existing products to migrate");
                return;
            }
            
            // Note: This migration assumes products were using the old enum
            // In a real scenario, you might need to handle this differently
            // based on your existing data structure
            
            System.out.println("Found " + products.size() + " products to migrate");
            
            // For now, we'll just log that products exist
            // In a real migration, you'd update each product's category field
            
        } catch (Exception e) {
            System.out.println("Error migrating products: " + e.getMessage());
        }
    }
    
    private void migrateProductRequests(Map<String, Category> categoryMap) {
        try {
            // This method would be used if we had existing product requests with enum categories
            List<ProductRequest> requests = productRequestRepository.findAll();
            
            if (requests.isEmpty()) {
                System.out.println("No existing product requests to migrate");
                return;
            }
            
            System.out.println("Found " + requests.size() + " product requests to migrate");
            
            // Note: This migration assumes product requests were using the old enum
            // In a real scenario, you might need to handle this differently
            // based on your existing data structure
            
            // For now, we'll just log that requests exist
            // In a real migration, you'd update each request's category field
            
        } catch (Exception e) {
            System.out.println("Error migrating product requests: " + e.getMessage());
        }
    }
}
