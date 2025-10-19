package com.welcomemobilecity.dto;

import com.welcomemobilecity.entity.ProductRequest;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductRequestDto {
    
    @NotBlank(message = "Product name is required")
    @Size(max = 200, message = "Product name must not exceed 200 characters")
    private String productName;
    
    @NotNull(message = "Category is required")
    private Long categoryId;
    
    @NotBlank(message = "Description is required")
    private String description;
    
    @DecimalMin(value = "0.0", inclusive = false, message = "Expected price must be greater than 0")
    private BigDecimal expectedPrice;
    
    private ProductRequest.Urgency urgency = ProductRequest.Urgency.MEDIUM;
}
