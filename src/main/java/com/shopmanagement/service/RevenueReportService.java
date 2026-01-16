package com.shopmanagement.service;

import com.shopmanagement.dto.RevenueReportDTO;
import com.shopmanagement.dto.RevenueReportDTO.TopProductDTO;
import com.shopmanagement.entity.SalesTransaction.PaymentMethod;
import com.shopmanagement.repository.SalesTransactionRepository;
import com.shopmanagement.repository.TransactionItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class RevenueReportService {

    private final SalesTransactionRepository transactionRepository;
    private final TransactionItemRepository itemRepository;

    public RevenueReportDTO getDailyReport(LocalDate date) {
        log.info("Generating daily revenue report for: {}", date);
        
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        
        return generateReport(date, startOfDay, endOfDay);
    }

    public RevenueReportDTO getWeeklyReport(LocalDate startDate) {
        log.info("Generating weekly revenue report starting from: {}", startDate);
        
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = startDate.plusDays(7).atTime(LocalTime.MAX);
        
        return generateReport(startDate, start, end);
    }

    public RevenueReportDTO getMonthlyReport(int year, int month) {
        log.info("Generating monthly revenue report for: {}/{}", year, month);
        
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.plusMonths(1).minusDays(1);
        
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);
        
        return generateReport(startDate, start, end);
    }

    public RevenueReportDTO getCustomRangeReport(LocalDate startDate, LocalDate endDate) {
        log.info("Generating custom range revenue report from {} to {}", startDate, endDate);
        
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);
        
        return generateReport(startDate, start, end);
    }

    private RevenueReportDTO generateReport(LocalDate reportDate, LocalDateTime startDate, LocalDateTime endDate) {
        // Get total revenue
        BigDecimal totalRevenue = transactionRepository.calculateTotalRevenue(startDate, endDate);
        if (totalRevenue == null) {
            totalRevenue = BigDecimal.ZERO;
        }
        
        // Get transaction count
        Long totalTransactions = transactionRepository.countTransactions(startDate, endDate);
        if (totalTransactions == null) {
            totalTransactions = 0L;
        }
        
        // Calculate average transaction value
        BigDecimal averageTransactionValue = totalTransactions > 0 ?
                totalRevenue.divide(BigDecimal.valueOf(totalTransactions), 2, RoundingMode.HALF_UP) :
                BigDecimal.ZERO;
        
        // Get payment method stats
        List<Object[]> paymentStats = transactionRepository.getPaymentMethodStats(startDate, endDate);
        Map<String, BigDecimal> revenueByPaymentMethod = new HashMap<>();
        Map<String, Long> transactionsByPaymentMethod = new HashMap<>();
        
        for (Object[] stat : paymentStats) {
            PaymentMethod method = (PaymentMethod) stat[0];
            Long count = (Long) stat[1];
            BigDecimal revenue = (BigDecimal) stat[2];
            
            revenueByPaymentMethod.put(method.name(), revenue);
            transactionsByPaymentMethod.put(method.name(), count);
        }
        
        // Get top selling products
        List<Object[]> topProducts = itemRepository.getTopSellingProducts(startDate, endDate);
        List<TopProductDTO> topSellingProducts = topProducts.stream()
                .limit(10)
                .map(p -> TopProductDTO.builder()
                        .productId((Long) p[0])
                        .productName((String) p[1])
                        .quantitySold(((Long) p[2]).intValue())
                        .revenue((BigDecimal) p[3])
                        .build())
                .collect(Collectors.toList());
        
        // Calculate previous period revenue for comparison
        long daysDifference = java.time.temporal.ChronoUnit.DAYS.between(
                startDate.toLocalDate(), endDate.toLocalDate());
        LocalDateTime previousStart = startDate.minusDays(daysDifference + 1);
        LocalDateTime previousEnd = startDate.minusDays(1);
        
        BigDecimal previousPeriodRevenue = transactionRepository.calculateTotalRevenue(previousStart, previousEnd);
        if (previousPeriodRevenue == null) {
            previousPeriodRevenue = BigDecimal.ZERO;
        }
        
        // Calculate growth percentage
        Double revenueGrowthPercentage = null;
        if (previousPeriodRevenue.compareTo(BigDecimal.ZERO) > 0) {
            revenueGrowthPercentage = totalRevenue.subtract(previousPeriodRevenue)
                    .divide(previousPeriodRevenue, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .doubleValue();
        }
        
        return RevenueReportDTO.builder()
                .reportDate(reportDate)
                .startDate(startDate.toLocalDate())
                .endDate(endDate.toLocalDate())
                .totalRevenue(totalRevenue)
                .totalDiscounts(BigDecimal.ZERO) // Would need to aggregate from transactions
                .totalTax(BigDecimal.ZERO) // Would need to aggregate from transactions
                .netRevenue(totalRevenue)
                .totalTransactions(totalTransactions)
                .averageTransactionValue(averageTransactionValue)
                .revenueByPaymentMethod(revenueByPaymentMethod)
                .transactionsByPaymentMethod(transactionsByPaymentMethod)
                .topSellingProducts(topSellingProducts)
                .previousPeriodRevenue(previousPeriodRevenue)
                .revenueGrowthPercentage(revenueGrowthPercentage)
                .build();
    }
}
