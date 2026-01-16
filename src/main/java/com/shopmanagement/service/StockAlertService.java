package com.shopmanagement.service;

import com.shopmanagement.dto.StockAlertDTO;
import com.shopmanagement.entity.Employee;
import com.shopmanagement.entity.Product;
import com.shopmanagement.entity.StockAlert;
import com.shopmanagement.entity.StockAlert.AlertStatus;
import com.shopmanagement.entity.StockAlert.AlertType;
import com.shopmanagement.exception.ResourceNotFoundException;
import com.shopmanagement.repository.EmployeeRepository;
import com.shopmanagement.repository.ProductRepository;
import com.shopmanagement.repository.StockAlertRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class StockAlertService {

    private final StockAlertRepository stockAlertRepository;
    private final ProductRepository productRepository;
    private final EmployeeRepository employeeRepository;

    public List<StockAlertDTO> getAllAlerts() {
        return stockAlertRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<StockAlertDTO> getActiveAlerts() {
        return stockAlertRepository.findByStatus(AlertStatus.ACTIVE).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<StockAlertDTO> getUnacknowledgedAlerts() {
        return stockAlertRepository.findActiveUnacknowledgedAlerts().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public StockAlertDTO getAlertById(Long id) {
        StockAlert alert = stockAlertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stock alert not found with id: " + id));
        return convertToDTO(alert);
    }

    public StockAlertDTO createAlert(StockAlertDTO dto) {
        log.info("Creating stock alert for product id: {}", dto.getProductId());
        
        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + dto.getProductId()));
        
        StockAlert alert = new StockAlert();
        alert.setProduct(product);
        alert.setAlertThreshold(dto.getAlertThreshold());
        alert.setCurrentStock(product.getQuantity());
        alert.setAlertType(dto.getAlertType());
        alert.setStatus(AlertStatus.ACTIVE);
        alert.setIsAcknowledged(false);
        alert.setNotes(dto.getNotes());
        
        StockAlert savedAlert = stockAlertRepository.save(alert);
        log.info("Created stock alert with id: {}", savedAlert.getId());
        
        return convertToDTO(savedAlert);
    }

    public StockAlertDTO acknowledgeAlert(Long id, Long employeeId) {
        log.info("Acknowledging stock alert with id: {}", id);
        
        StockAlert alert = stockAlertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stock alert not found with id: " + id));
        
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));
        
        alert.setIsAcknowledged(true);
        alert.setAcknowledgedAt(LocalDateTime.now());
        alert.setAcknowledgedBy(employee);
        alert.setStatus(AlertStatus.ACKNOWLEDGED);
        
        StockAlert savedAlert = stockAlertRepository.save(alert);
        return convertToDTO(savedAlert);
    }

    public StockAlertDTO resolveAlert(Long id) {
        log.info("Resolving stock alert with id: {}", id);
        
        StockAlert alert = stockAlertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stock alert not found with id: " + id));
        
        alert.setStatus(AlertStatus.RESOLVED);
        
        StockAlert savedAlert = stockAlertRepository.save(alert);
        return convertToDTO(savedAlert);
    }

    public StockAlertDTO dismissAlert(Long id) {
        log.info("Dismissing stock alert with id: {}", id);
        
        StockAlert alert = stockAlertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stock alert not found with id: " + id));
        
        alert.setStatus(AlertStatus.DISMISSED);
        
        StockAlert savedAlert = stockAlertRepository.save(alert);
        return convertToDTO(savedAlert);
    }

    public void deleteAlert(Long id) {
        log.info("Deleting stock alert with id: {}", id);
        
        StockAlert alert = stockAlertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stock alert not found with id: " + id));
        
        stockAlertRepository.delete(alert);
        log.info("Deleted stock alert with id: {}", id);
    }

    public List<StockAlertDTO> getAlertsByProduct(Long productId) {
        return stockAlertRepository.findByProductId(productId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<StockAlertDTO> getAlertsByType(AlertType type) {
        return stockAlertRepository.findByAlertType(type).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Long countActiveAlerts() {
        return stockAlertRepository.countActiveAlerts();
    }

    public void checkAndCreateAlerts() {
        log.info("Running stock alert check");
        
        List<Product> lowStockProducts = productRepository.findLowStockProducts();
        List<Product> outOfStockProducts = productRepository.findOutOfStockProducts();
        
        for (Product product : outOfStockProducts) {
            createAlertIfNotExists(product, AlertType.OUT_OF_STOCK);
        }
        
        for (Product product : lowStockProducts) {
            if (!outOfStockProducts.contains(product)) {
                createAlertIfNotExists(product, AlertType.LOW_STOCK);
            }
        }
        
        log.info("Stock alert check completed");
    }

    private void createAlertIfNotExists(Product product, AlertType alertType) {
        List<StockAlert> existingAlerts = stockAlertRepository.findByProductId(product.getId());
        boolean hasActiveAlert = existingAlerts.stream()
                .anyMatch(a -> a.getStatus() == AlertStatus.ACTIVE && a.getAlertType() == alertType);
        
        if (!hasActiveAlert) {
            StockAlert alert = StockAlert.builder()
                    .product(product)
                    .alertThreshold(product.getMinStockThreshold() != null ? product.getMinStockThreshold() : 10)
                    .currentStock(product.getQuantity())
                    .alertType(alertType)
                    .status(AlertStatus.ACTIVE)
                    .isAcknowledged(false)
                    .build();
            
            stockAlertRepository.save(alert);
            log.warn("Created {} alert for product: {}", alertType, product.getName());
        }
    }

    private StockAlertDTO convertToDTO(StockAlert alert) {
        return StockAlertDTO.builder()
                .id(alert.getId())
                .productId(alert.getProduct().getId())
                .productName(alert.getProduct().getName())
                .productSku(alert.getProduct().getSku())
                .alertThreshold(alert.getAlertThreshold())
                .currentStock(alert.getCurrentStock())
                .alertType(alert.getAlertType())
                .status(alert.getStatus())
                .isAcknowledged(alert.getIsAcknowledged())
                .acknowledgedAt(alert.getAcknowledgedAt())
                .acknowledgedById(alert.getAcknowledgedBy() != null ? alert.getAcknowledgedBy().getId() : null)
                .acknowledgedByName(alert.getAcknowledgedBy() != null ? alert.getAcknowledgedBy().getFullName() : null)
                .notes(alert.getNotes())
                .createdAt(alert.getCreatedAt())
                .build();
    }
}
