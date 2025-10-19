package com.welcomemobilecity.controller;

import com.welcomemobilecity.dto.ProductMapper;
import com.welcomemobilecity.entity.Category;
import com.welcomemobilecity.entity.Product;
import com.welcomemobilecity.service.CategoryService;
import com.welcomemobilecity.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
    
    @GetMapping("/test")
    public ResponseEntity<String> testEndpoint() {
        return ResponseEntity.ok("Product controller is working");
    }
    
    @GetMapping("/simple")
    public ResponseEntity<List<Map<String, Object>>> getSimpleProducts() {
        try {
            List<Product> products = productService.getAllProducts(PageRequest.of(0, 5)).getContent();
            List<Map<String, Object>> simpleProducts = products.stream()
                .map(product -> {
                    Map<String, Object> simpleProduct = new HashMap<>();
                    simpleProduct.put("id", product.getId());
                    simpleProduct.put("name", product.getName());
                    simpleProduct.put("description", product.getDescription());
                    simpleProduct.put("price", product.getPrice());
                    simpleProduct.put("quantity", product.getQuantity());
                    simpleProduct.put("brand", product.getBrand());
                    simpleProduct.put("imageUrl", product.getImageUrl());
                    simpleProduct.put("active", product.getActive());
                    if (product.getCategory() != null) {
                        Map<String, Object> category = new HashMap<>();
                        category.put("id", product.getCategory().getId());
                        category.put("name", product.getCategory().getName());
                        simpleProduct.put("category", category);
                    }
                    return simpleProduct;
                })
                .collect(java.util.stream.Collectors.toList());
            return ResponseEntity.ok(simpleProducts);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }
    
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

//            // Convert products to simple format to avoid serialization issues
//            List<Map<String, Object>> simpleProducts = products.getContent().stream()
//                .map(product -> {
//                    Map<String, Object> simpleProduct = new HashMap<>();
//                    simpleProduct.put("id", product.getId());
//                    simpleProduct.put("name", product.getName());
//                    simpleProduct.put("description", product.getDescription());
//                    simpleProduct.put("price", product.getPrice());
//                    simpleProduct.put("quantity", product.getQuantity());
//                    simpleProduct.put("brand", product.getBrand());
//                    simpleProduct.put("imageUrl", product.getImageUrl());
//                    simpleProduct.put("active", product.getActive());
//                    if (product.getCategory() != null) {
//                        Map<String, Object> categoryMap = new HashMap<>();
//                        categoryMap.put("id", product.getCategory().getId());
//                        categoryMap.put("name", product.getCategory().getName());
//                        simpleProduct.put("category", categoryMap);
//                    }
//                    return simpleProduct;
//                })
//                .collect(java.util.stream.Collectors.toList());


            Map<String, Object> response = new HashMap<>();
            response.put("products", products.getContent().stream().map(ProductMapper::toDTO));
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
                Product p = product.get();
                Map<String, Object> simpleProduct = new HashMap<>();
                simpleProduct.put("id", p.getId());
                simpleProduct.put("name", p.getName());
                simpleProduct.put("description", p.getDescription());
                simpleProduct.put("price", p.getPrice());
                simpleProduct.put("quantity", p.getQuantity());
                simpleProduct.put("brand", p.getBrand());
                simpleProduct.put("imageUrl", p.getImageUrl());
                simpleProduct.put("active", p.getActive());
                if (p.getCategory() != null) {
                    Map<String, Object> categoryMap = new HashMap<>();
                    categoryMap.put("id", p.getCategory().getId());
                    categoryMap.put("name", p.getCategory().getName());
                    simpleProduct.put("category", categoryMap);
                }
                return ResponseEntity.ok(simpleProduct);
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
