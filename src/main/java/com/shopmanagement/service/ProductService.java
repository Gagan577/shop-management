package com.shopmanagement.service;

import com.shopmanagement.dto.ProductDTO;
import com.shopmanagement.entity.Product;
import com.shopmanagement.entity.Supplier;
import com.shopmanagement.entity.StockAlert;
import com.shopmanagement.exception.ResourceNotFoundException;
import com.shopmanagement.repository.ProductRepository;
import com.shopmanagement.repository.SupplierRepository;
import com.shopmanagement.repository.StockAlertRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;
    private final StockAlertRepository stockAlertRepository;

    public List<ProductDTO> getAllProducts() {
        log.debug("Fetching all products");
        return productRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ProductDTO> getActiveProducts() {
        log.debug("Fetching active products");
        return productRepository.findByIsActiveTrue().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public ProductDTO getProductById(Long id) {
        log.debug("Fetching product with id: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return convertToDTO(product);
    }

    public ProductDTO getProductBySku(String sku) {
        log.debug("Fetching product with sku: {}", sku);
        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with SKU: " + sku));
        return convertToDTO(product);
    }

    public ProductDTO createProduct(ProductDTO dto) {
        log.info("Creating new product with SKU: {}", dto.getSku());
        
        if (productRepository.findBySku(dto.getSku()).isPresent()) {
            throw new IllegalArgumentException("Product with SKU " + dto.getSku() + " already exists");
        }
        
        Product product = convertToEntity(dto);
        product.setIsActive(true);
        
        if (dto.getSupplierId() != null) {
            Supplier supplier = supplierRepository.findById(dto.getSupplierId())
                    .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + dto.getSupplierId()));
            product.setSupplier(supplier);
        }
        
        Product savedProduct = productRepository.save(product);
        log.info("Created product with id: {}", savedProduct.getId());
        
        checkAndCreateStockAlert(savedProduct);
        
        return convertToDTO(savedProduct);
    }

    public ProductDTO updateProduct(Long id, ProductDTO dto) {
        log.info("Updating product with id: {}", id);
        
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        
        existingProduct.setName(dto.getName());
        existingProduct.setDescription(dto.getDescription());
        existingProduct.setPrice(dto.getPrice());
        existingProduct.setQuantity(dto.getQuantity());
        existingProduct.setCategory(dto.getCategory());
        existingProduct.setBrand(dto.getBrand());
        existingProduct.setMinStockThreshold(dto.getMinStockThreshold());
        
        if (dto.getSupplierId() != null) {
            Supplier supplier = supplierRepository.findById(dto.getSupplierId())
                    .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with id: " + dto.getSupplierId()));
            existingProduct.setSupplier(supplier);
        }
        
        if (dto.getIsActive() != null) {
            existingProduct.setIsActive(dto.getIsActive());
        }
        
        Product savedProduct = productRepository.save(existingProduct);
        log.info("Updated product with id: {}", savedProduct.getId());
        
        checkAndCreateStockAlert(savedProduct);
        
        return convertToDTO(savedProduct);
    }

    public void deleteProduct(Long id) {
        log.info("Deleting product with id: {}", id);
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        
        product.setIsActive(false);
        productRepository.save(product);
        log.info("Soft deleted product with id: {}", id);
    }

    public List<ProductDTO> getProductsByCategory(String category) {
        return productRepository.findByCategory(category).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ProductDTO> getProductsByBrand(String brand) {
        return productRepository.findByBrand(brand).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ProductDTO> searchProducts(String searchTerm) {
        return productRepository.searchProducts(searchTerm).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ProductDTO> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return productRepository.findByPriceRange(minPrice, maxPrice).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ProductDTO> getLowStockProducts() {
        return productRepository.findLowStockProducts().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<String> getAllCategories() {
        return productRepository.findAllCategories();
    }

    public List<String> getAllBrands() {
        return productRepository.findAllBrands();
    }

    public ProductDTO updateStock(Long id, Integer quantity) {
        log.info("Updating stock for product id: {} with quantity: {}", id, quantity);
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        
        product.setQuantity(quantity);
        Product savedProduct = productRepository.save(product);
        
        checkAndCreateStockAlert(savedProduct);
        
        return convertToDTO(savedProduct);
    }

    private void checkAndCreateStockAlert(Product product) {
        if (product.getMinStockThreshold() != null && product.getQuantity() <= product.getMinStockThreshold()) {
            StockAlert.AlertType alertType = product.getQuantity() == 0 ? 
                    StockAlert.AlertType.OUT_OF_STOCK : StockAlert.AlertType.LOW_STOCK;
            
            StockAlert alert = StockAlert.builder()
                    .product(product)
                    .alertThreshold(product.getMinStockThreshold())
                    .currentStock(product.getQuantity())
                    .alertType(alertType)
                    .status(StockAlert.AlertStatus.ACTIVE)
                    .isAcknowledged(false)
                    .build();
            
            stockAlertRepository.save(alert);
            log.warn("Stock alert created for product: {} - Current stock: {}", product.getName(), product.getQuantity());
        }
    }

    private ProductDTO convertToDTO(Product product) {
        return ProductDTO.builder()
                .id(product.getId())
                .sku(product.getSku())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .quantity(product.getQuantity())
                .category(product.getCategory())
                .brand(product.getBrand())
                .supplierId(product.getSupplier() != null ? product.getSupplier().getId() : null)
                .supplierName(product.getSupplier() != null ? product.getSupplier().getName() : null)
                .minStockThreshold(product.getMinStockThreshold())
                .isActive(product.getIsActive())
                .build();
    }

    private Product convertToEntity(ProductDTO dto) {
        return Product.builder()
                .sku(dto.getSku())
                .name(dto.getName())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .quantity(dto.getQuantity())
                .category(dto.getCategory())
                .brand(dto.getBrand())
                .minStockThreshold(dto.getMinStockThreshold())
                .isActive(dto.getIsActive())
                .build();
    }
}
