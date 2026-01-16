package com.shopmanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "stock_alerts")
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockAlert {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    
    @Column(name = "alert_threshold", nullable = false)
    private Integer alertThreshold;
    
    @Column(name = "current_stock", nullable = false)
    private Integer currentStock;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "alert_type")
    private AlertType alertType;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private AlertStatus status = AlertStatus.ACTIVE;
    
    @Column(name = "is_acknowledged")
    private Boolean isAcknowledged = false;
    
    @Column(name = "acknowledged_at")
    private LocalDateTime acknowledgedAt;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "acknowledged_by")
    private Employee acknowledgedBy;
    
    @Column(length = 500)
    private String notes;
    
    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    public enum AlertType {
        LOW_STOCK, OUT_OF_STOCK, REORDER_POINT, OVERSTOCK
    }
    
    public enum AlertStatus {
        ACTIVE, ACKNOWLEDGED, RESOLVED, DISMISSED
    }
}
