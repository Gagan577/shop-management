package com.shopmanagement.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RevenueReportDTO {
    
    private LocalDate reportDate;
    private LocalDate startDate;
    private LocalDate endDate;
    
    private BigDecimal totalRevenue;
    private BigDecimal totalDiscounts;
    private BigDecimal totalTax;
    private BigDecimal netRevenue;
    
    private Long totalTransactions;
    private BigDecimal averageTransactionValue;
    
    private Map<String, BigDecimal> revenueByPaymentMethod;
    private Map<String, Long> transactionsByPaymentMethod;
    
    private List<TopProductDTO> topSellingProducts;
    
    private BigDecimal previousPeriodRevenue;
    private Double revenueGrowthPercentage;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TopProductDTO {
        private Long productId;
        private String productName;
        private Integer quantitySold;
        private BigDecimal revenue;
    }
}
