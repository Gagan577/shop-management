package com.shopmanagement.repository;

import com.shopmanagement.entity.StockAlert;
import com.shopmanagement.entity.StockAlert.AlertStatus;
import com.shopmanagement.entity.StockAlert.AlertType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockAlertRepository extends JpaRepository<StockAlert, Long> {
    
    List<StockAlert> findByProductId(Long productId);
    
    List<StockAlert> findByStatus(AlertStatus status);
    
    List<StockAlert> findByAlertType(AlertType alertType);
    
    List<StockAlert> findByIsAcknowledgedFalse();
    
    @Query("SELECT sa FROM StockAlert sa WHERE sa.status = 'ACTIVE' AND sa.isAcknowledged = false")
    List<StockAlert> findActiveUnacknowledgedAlerts();
    
    @Query("SELECT COUNT(sa) FROM StockAlert sa WHERE sa.status = 'ACTIVE'")
    Long countActiveAlerts();
    
    @Query("SELECT sa.alertType, COUNT(sa) FROM StockAlert sa WHERE sa.status = 'ACTIVE' GROUP BY sa.alertType")
    List<Object[]> getAlertTypeDistribution();
}
