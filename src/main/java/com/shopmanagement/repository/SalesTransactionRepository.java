package com.shopmanagement.repository;

import com.shopmanagement.entity.SalesTransaction;
import com.shopmanagement.entity.SalesTransaction.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SalesTransactionRepository extends JpaRepository<SalesTransaction, Long> {
    
    Optional<SalesTransaction> findByTransactionNumber(String transactionNumber);
    
    List<SalesTransaction> findByCustomerId(Long customerId);
    
    List<SalesTransaction> findByEmployeeId(Long employeeId);
    
    List<SalesTransaction> findByStatus(TransactionStatus status);
    
    @Query("SELECT t FROM SalesTransaction t WHERE t.transactionDate BETWEEN :startDate AND :endDate")
    List<SalesTransaction> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT SUM(t.totalAmount) FROM SalesTransaction t WHERE t.status = 'COMPLETED' AND t.transactionDate BETWEEN :startDate AND :endDate")
    BigDecimal calculateTotalRevenue(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(t) FROM SalesTransaction t WHERE t.status = 'COMPLETED' AND t.transactionDate BETWEEN :startDate AND :endDate")
    Long countTransactions(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT t.paymentMethod, COUNT(t), SUM(t.totalAmount) FROM SalesTransaction t WHERE t.status = 'COMPLETED' AND t.transactionDate BETWEEN :startDate AND :endDate GROUP BY t.paymentMethod")
    List<Object[]> getPaymentMethodStats(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
