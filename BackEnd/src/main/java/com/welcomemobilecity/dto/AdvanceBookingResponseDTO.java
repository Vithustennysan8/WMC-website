package com.welcomemobilecity.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class AdvanceBookingResponseDTO {
    private Long id;
    private String product;
    private String user;
    private String userEmail;
    private Integer quantity;
    private BigDecimal totalAmount;
    private LocalDate preferredDate;
    private String notes;
    private String status;
    private String adminNotes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
