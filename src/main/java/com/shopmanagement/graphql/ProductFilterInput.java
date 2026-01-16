package com.shopmanagement.graphql;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductFilterInput {
    private String category;
    private String brand;
    private Double minPrice;
    private Double maxPrice;
    private Boolean inStock;
    private String searchTerm;
}
