package com.welcomemobilecity.dto;

import com.welcomemobilecity.entity.Notification;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDto {
    private Long id;
    private String title;
    private String message;
    private Notification.Type type;
    private Notification.TargetUsers targetUsers;
    private Integer recipientCount;
    private Boolean isRead;
    private LocalDateTime createdAt;
    private Long userId;
    private String userName;
    private String userEmail;
    
    // Additional fields for specific notification types
    private String entityType; // PRODUCT_REQUEST, BOOKING, REPAIR
    private Long entityId;
    private String entityStatus;
    private String action; // CREATED, UPDATED, STATUS_CHANGED, etc.
}
