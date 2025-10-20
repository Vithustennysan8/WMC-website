package com.welcomemobilecity.controller;

import com.welcomemobilecity.dto.ProductResponseDTO;
import com.welcomemobilecity.dto.Mapper;
import com.welcomemobilecity.entity.Category;
import com.welcomemobilecity.entity.Product;
import com.welcomemobilecity.entity.User;
import com.welcomemobilecity.service.AuthService;
import com.welcomemobilecity.service.CategoryService;
import com.welcomemobilecity.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/products")
@CrossOrigin(origins = "*")
public class ProductController {
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private CategoryService categoryService;

    @Autowired
    private AuthService authService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String search) {
        
        try {
            Sort sortObj = Sort.by(Sort.Direction.ASC, "name");
            if (sort != null) {
                sortObj = switch (sort) {
                    case "name-desc" -> Sort.by(Sort.Direction.DESC, "name");
                    case "price" -> Sort.by(Sort.Direction.ASC, "price");
                    case "price-desc" -> Sort.by(Sort.Direction.DESC, "price");
                    case "created" -> Sort.by(Sort.Direction.DESC, "createdAt");
                    default -> sortObj;
                };
            }
            
            Pageable pageable = PageRequest.of(page, size, sortObj);
            Page<Product> products;
            
            if (search != null && !search.trim().isEmpty()) {
                if (category != null && !category.trim().isEmpty()) {
                    try {
                        Long categoryId = Long.parseLong(category);
                        Category categoryEntity = categoryService.getCategoryById(categoryId)
                                .orElseThrow(() -> new RuntimeException("Category not found"));
                        products = productService.searchProductsByCategory(categoryEntity, search, pageable);
                    } catch (NumberFormatException e) {
                        products = productService.searchProducts(search, pageable);
                    }
                } else {
                    products = productService.searchProducts(search, pageable);
                }
            } else if (category != null && !category.trim().isEmpty()) {
                try {
                    Long categoryId = Long.parseLong(category);
                    Category categoryEntity = categoryService.getCategoryById(categoryId)
                            .orElseThrow(() -> new RuntimeException("Category not found"));
                    products = productService.getProductsByCategory(categoryEntity, pageable);
                } catch (NumberFormatException e) {
                    products = productService.getAllProducts(pageable);
                }
            } else {
                products = productService.getAllProducts(pageable);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("products", products.getContent().stream().map(Mapper::toDTO));
            response.put("currentPage", products.getNumber());
            response.put("totalItems", products.getTotalElements());
            response.put("totalPages", products.getTotalPages());
            response.put("hasNext", products.hasNext());
            response.put("hasPrevious", products.hasPrevious());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("message", "Error fetching products: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getProductById(@PathVariable Long id) {
        try {
            Optional<Product> product = productService.getProductById(id);
            if (product.isPresent()) {
                Optional<ProductResponseDTO> productDTO = product.map(Mapper::toDTO);
                return ResponseEntity.ok(productDTO);
            } else {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Product not found");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error fetching product: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createProduct(@Valid @RequestBody Product product) {
        try {
            User currentUser = authService.getCurrentUser();

            if (currentUser.getRole() != User.Role.ADMIN) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Access denied");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
            }

            Product createdProduct = productService.createProduct(product);
            return ResponseEntity.ok(createdProduct);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Error creating product: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable Long id, @Valid @RequestBody Product productDetails) {
        try {
            User currentUser = authService.getCurrentUser();

            if (currentUser.getRole() != User.Role.ADMIN) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Access denied");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
            }

            Product updatedProduct = productService.updateProduct(id, productDetails);
            return ResponseEntity.ok(updatedProduct);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        try {
            User currentUser = authService.getCurrentUser();

            if (currentUser.getRole() != User.Role.ADMIN) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Access denied");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
            }

            productService.deleteProduct(id);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Product deleted successfully");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<Product>> getProductsByCategory(@PathVariable Long categoryId) {
        try {
            Category category = categoryService.getCategoryById(categoryId)
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            List<Product> products = productService.getProductsByCategory(category, PageRequest.of(0, 100)).getContent();
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<Product>> searchProducts(@RequestParam String q) {
        try {
            List<Product> products = productService.searchProducts(q, PageRequest.of(0, 100)).getContent();
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
