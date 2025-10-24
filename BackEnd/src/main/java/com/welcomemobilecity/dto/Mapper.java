package com.welcomemobilecity.dto;

import com.welcomemobilecity.entity.AdvanceBooking;
import com.welcomemobilecity.entity.Product;
import com.welcomemobilecity.entity.ProductRequest;

public class Mapper {

    public static ProductResponseDTO toDTO(Product product) {
        if (product == null) {
            return null;
        }

        return ProductResponseDTO.builder()
                .id(product.getId())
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

    public static ProductRequestResponseDTO toDTO(ProductRequest productRequest){
        if (productRequest == null) {
            return null;
        }

        return ProductRequestResponseDTO.builder()
                .id(productRequest.getId())
                .productName(productRequest.getProductName())
                .category(productRequest.getCategory() != null ? productRequest.getCategory().getName() : null)
                .description(productRequest.getDescription())
                .expectedPrice(productRequest.getExpectedPrice())
                .urgency(productRequest.getUrgency().name().toLowerCase())
                .status(productRequest.getStatus().name().toLowerCase())
                .createdAt(productRequest.getCreatedAt())
                .adminReply(productRequest.getAdminReply())
                .user(productRequest.getUser() != null ? productRequest.getUser().getName() : null)
                .userEmail(productRequest.getUser() != null ? productRequest.getUser().getEmail() : null)
                .build();
    }

    public static AdvanceBookingResponseDTO toDTO(AdvanceBooking advanceBooking) {
        if (advanceBooking == null) {
            return null;
        }

        return AdvanceBookingResponseDTO.builder()
                .id(advanceBooking.getId())
                .product(advanceBooking.getProduct() != null ? advanceBooking.getProduct().getName() : null)
                .user(advanceBooking.getUser() != null ? advanceBooking.getUser().getName() : null)
                .userEmail(advanceBooking.getUser() != null ? advanceBooking.getUser().getEmail() : null)
                .quantity(advanceBooking.getQuantity())
                .totalAmount(advanceBooking.getTotalAmount())
                .preferredDate(advanceBooking.getPreferredDate())
                .notes(advanceBooking.getNotes())
                .status(advanceBooking.getStatus().name().toLowerCase())
                .adminNotes(advanceBooking.getAdminNotes())
                .createdAt(advanceBooking.getCreatedAt())
                .updatedAt(advanceBooking.getUpdatedAt())
                .build();
    }
}
