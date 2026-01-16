package com.shopmanagement.dto;

import com.shopmanagement.entity.SalesTransaction.PaymentMethod;
import com.shopmanagement.entity.SalesTransaction.TransactionStatus;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SalesTransactionDTO {
    
    private Long id;
    
    private String transactionNumber;
    
    private Long customerId;
    private String customerName;
    
    private Long employeeId;
    private String employeeName;
    
    @NotEmpty(message = "Transaction must have at least one item")
    private List<TransactionItemDTO> items;
    
    private BigDecimal subtotal;
    private BigDecimal discountAmount;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    
    private Long couponId;
    private String couponCode;
    
    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;
    
    private TransactionStatus status;
    
    private Integer loyaltyPointsEarned;
    private Integer loyaltyPointsUsed;
    
    private LocalDateTime transactionDate;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TransactionItemDTO {
        private Long id;
        
        @NotNull(message = "Product ID is required")
        private Long productId;
        private String productName;
        private String productSku;
        
        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        private Integer quantity;
        
        private BigDecimal unitPrice;
        private BigDecimal discountAmount;
        private BigDecimal totalPrice;
    }
}
