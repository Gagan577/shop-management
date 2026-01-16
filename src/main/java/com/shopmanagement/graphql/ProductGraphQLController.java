package com.shopmanagement.graphql;

import com.shopmanagement.dto.ProductDTO;
import com.shopmanagement.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
@Slf4j
public class ProductGraphQLController {

    private final ProductService productService;

    @QueryMapping
    public List<ProductDTO> products(@Argument ProductFilterInput filter) {
        log.debug("GraphQL query: products with filter: {}", filter);
        
        List<ProductDTO> products = productService.getAllProducts();
        
        if (filter != null) {
            if (filter.getCategory() != null) {
                products = products.stream()
                        .filter(p -> filter.getCategory().equals(p.getCategory()))
                        .collect(Collectors.toList());
            }
            if (filter.getBrand() != null) {
                products = products.stream()
                        .filter(p -> filter.getBrand().equals(p.getBrand()))
                        .collect(Collectors.toList());
            }
            if (filter.getMinPrice() != null) {
                products = products.stream()
                        .filter(p -> p.getPrice().compareTo(BigDecimal.valueOf(filter.getMinPrice())) >= 0)
                        .collect(Collectors.toList());
            }
            if (filter.getMaxPrice() != null) {
                products = products.stream()
                        .filter(p -> p.getPrice().compareTo(BigDecimal.valueOf(filter.getMaxPrice())) <= 0)
                        .collect(Collectors.toList());
            }
            if (Boolean.TRUE.equals(filter.getInStock())) {
                products = products.stream()
                        .filter(p -> p.getQuantity() > 0)
                        .collect(Collectors.toList());
            }
            if (filter.getSearchTerm() != null) {
                String term = filter.getSearchTerm().toLowerCase();
                products = products.stream()
                        .filter(p -> p.getName().toLowerCase().contains(term) || 
                                    (p.getDescription() != null && p.getDescription().toLowerCase().contains(term)))
                        .collect(Collectors.toList());
            }
        }
        
        return products;
    }

    @QueryMapping
    public ProductDTO product(@Argument Long id) {
        log.debug("GraphQL query: product by id: {}", id);
        return productService.getProductById(id);
    }

    @QueryMapping
    public ProductDTO productBySku(@Argument String sku) {
        log.debug("GraphQL query: product by sku: {}", sku);
        return productService.getProductBySku(sku);
    }

    @QueryMapping
    public List<ProductDTO> productsByCategory(@Argument String category) {
        log.debug("GraphQL query: products by category: {}", category);
        return productService.getProductsByCategory(category);
    }

    @QueryMapping
    public List<ProductDTO> productsByBrand(@Argument String brand) {
        log.debug("GraphQL query: products by brand: {}", brand);
        return productService.getProductsByBrand(brand);
    }

    @QueryMapping
    public List<ProductDTO> lowStockProducts() {
        log.debug("GraphQL query: low stock products");
        return productService.getLowStockProducts();
    }

    @QueryMapping
    public List<ProductDTO> searchProducts(@Argument String term) {
        log.debug("GraphQL query: search products with term: {}", term);
        return productService.searchProducts(term);
    }

    @QueryMapping
    public List<String> allCategories() {
        log.debug("GraphQL query: all categories");
        return productService.getAllCategories();
    }

    @QueryMapping
    public List<String> allBrands() {
        log.debug("GraphQL query: all brands");
        return productService.getAllBrands();
    }

    @MutationMapping
    public ProductDTO createProduct(@Argument ProductInput input) {
        log.info("GraphQL mutation: create product");
        ProductDTO productDTO = mapInputToDTO(input);
        return productService.createProduct(productDTO);
    }

    @MutationMapping
    public ProductDTO updateProduct(@Argument Long id, @Argument ProductInput input) {
        log.info("GraphQL mutation: update product with id: {}", id);
        ProductDTO productDTO = mapInputToDTO(input);
        return productService.updateProduct(id, productDTO);
    }

    @MutationMapping
    public Boolean deleteProduct(@Argument Long id) {
        log.info("GraphQL mutation: delete product with id: {}", id);
        productService.deleteProduct(id);
        return true;
    }

    @MutationMapping
    public ProductDTO updateProductStock(@Argument Long id, @Argument Integer quantity) {
        log.info("GraphQL mutation: update stock for product id: {} with quantity: {}", id, quantity);
        return productService.updateStock(id, quantity);
    }

    private ProductDTO mapInputToDTO(ProductInput input) {
        return ProductDTO.builder()
                .sku(input.getSku())
                .name(input.getName())
                .description(input.getDescription())
                .price(BigDecimal.valueOf(input.getPrice()))
                .quantity(input.getQuantity())
                .category(input.getCategory())
                .brand(input.getBrand())
                .supplierId(input.getSupplierId())
                .minStockThreshold(input.getMinStockThreshold())
                .build();
    }
}
