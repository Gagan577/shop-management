package com.shopmanagement.dto;

import com.shopmanagement.entity.StockAlert.AlertStatus;
import com.shopmanagement.entity.StockAlert.AlertType;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockAlertDTO {
    
    private Long id;
    
    @NotNull(message = "Product ID is required")
    private Long productId;
    private String productName;
    private String productSku;
    
    @NotNull(message = "Alert threshold is required")
    @Min(value = 0, message = "Alert threshold cannot be negative")
    private Integer alertThreshold;
    
    private Integer currentStock;
    
    @NotNull(message = "Alert type is required")
    private AlertType alertType;
    
    private AlertStatus status;
    
    private Boolean isAcknowledged;
    private LocalDateTime acknowledgedAt;
    
    private Long acknowledgedById;
    private String acknowledgedByName;
    
    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;
    
    private LocalDateTime createdAt;
}
