package com.shopmanagement.repository;

import com.shopmanagement.entity.TransactionItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionItemRepository extends JpaRepository<TransactionItem, Long> {
    
    List<TransactionItem> findByTransactionId(Long transactionId);
    
    List<TransactionItem> findByProductId(Long productId);
    
    @Query("SELECT ti.product.id, ti.product.name, SUM(ti.quantity), SUM(ti.totalPrice) FROM TransactionItem ti " +
           "WHERE ti.transaction.transactionDate BETWEEN :startDate AND :endDate " +
           "GROUP BY ti.product.id, ti.product.name ORDER BY SUM(ti.quantity) DESC")
    List<Object[]> getTopSellingProducts(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
}
