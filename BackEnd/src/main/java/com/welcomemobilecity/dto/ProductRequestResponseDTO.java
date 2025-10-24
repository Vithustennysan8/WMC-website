package com.welcomemobilecity.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class ProductRequestResponseDTO {
    private Long id;
    private String productName;
    private String category;
    private String description;
    private BigDecimal expectedPrice;
    private String urgency;
    private String status;
    private LocalDateTime createdAt;
    private String adminReply;
    private String user;
    private String userEmail;
}
