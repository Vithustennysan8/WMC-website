package com.welcomemobilecity.dto;

import com.welcomemobilecity.entity.Product;
import com.welcomemobilecity.entity.ProductRequest;

public class ProductMapper {

    public static ProductDTO toDTO(Product product) {
        if (product == null) {
            return null;
        }

        return ProductDTO.builder()
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .quantity(product.getQuantity())
                .category(product.getCategory() != null ? product.getCategory().getName() : null)
                .brand(product.getBrand())
                .sku(product.getSku())
                .imageUrl(product.getImageUrl())
                .active(product.getActive())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    public static ProductResponseDTO toDTO(ProductRequest productRequest){
        if (productRequest == null) {
            return null;
        }

        return ProductResponseDTO.builder()
                .productName(productRequest.getProductName())
                .category(productRequest.getCategory() != null ? productRequest.getCategory().getName() : null)
                .description(productRequest.getDescription())
                .expectedPrice(productRequest.getExpectedPrice())
                .urgency(productRequest.getUrgency().name().toLowerCase())
                .status(productRequest.getStatus().name().toLowerCase())
                .createdAt(productRequest.getCreatedAt())
                .adminReply(productRequest.getAdminReply())
                .user(productRequest.getUser() != null ? productRequest.getUser().getName() : null)
                .build();
    }
}
