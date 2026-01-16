package com.shopmanagement.dto;

import com.shopmanagement.entity.PurchaseOrder.OrderStatus;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PurchaseOrderDTO {
    
    private Long id;
    
    private String orderNumber;
    
    @NotNull(message = "Supplier ID is required")
    private Long supplierId;
    private String supplierName;
    
    @NotEmpty(message = "Purchase order must have at least one item")
    private List<PurchaseOrderItemDTO> items;
    
    private BigDecimal totalAmount;
    
    private OrderStatus status;
    
    private LocalDateTime orderDate;
    private LocalDateTime expectedDeliveryDate;
    private LocalDateTime actualDeliveryDate;
    
    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;
    
    private Long createdById;
    private String createdByName;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PurchaseOrderItemDTO {
        private Long id;
        
        @NotNull(message = "Product ID is required")
        private Long productId;
        private String productName;
        private String productSku;
        
        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        private Integer quantity;
        
        @NotNull(message = "Unit price is required")
        @DecimalMin(value = "0.01", message = "Unit price must be greater than 0")
        private BigDecimal unitPrice;
        
        private BigDecimal totalPrice;
        private Integer receivedQuantity;
    }
}
