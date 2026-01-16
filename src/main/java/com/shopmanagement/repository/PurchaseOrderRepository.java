package com.shopmanagement.repository;

import com.shopmanagement.entity.PurchaseOrder;
import com.shopmanagement.entity.PurchaseOrder.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    
    Optional<PurchaseOrder> findByOrderNumber(String orderNumber);
    
    List<PurchaseOrder> findBySupplierId(Long supplierId);
    
    List<PurchaseOrder> findByStatus(OrderStatus status);
    
    List<PurchaseOrder> findByCreatedById(Long employeeId);
    
    @Query("SELECT po FROM PurchaseOrder po WHERE po.orderDate BETWEEN :startDate AND :endDate")
    List<PurchaseOrder> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT po FROM PurchaseOrder po WHERE po.status IN ('ORDERED', 'SHIPPED') AND po.expectedDeliveryDate < :date")
    List<PurchaseOrder> findOverdueOrders(@Param("date") LocalDateTime date);
}
