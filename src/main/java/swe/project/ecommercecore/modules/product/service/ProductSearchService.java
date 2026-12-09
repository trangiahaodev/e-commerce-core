/*
 * @ (#) ProductSearchService.java    1.0     14/08/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.product.service;


/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    14/08/2026
 */

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import swe.project.ecommercecore.modules.product.dto.ProductResponseDTO;
import swe.project.ecommercecore.modules.product.entity.Product;
import swe.project.ecommercecore.modules.product.repository.ProductRepository;
import swe.project.ecommercecore.modules.product.repository.ProductSpecification;

import java.util.Arrays;
import java.util.List;

@Service
public class ProductSearchService {
    private final ProductRepository productRepository;

    public ProductSearchService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Page<ProductResponseDTO> searchProducts(
            String category, String search, Double minPrice, Double maxPrice,
            String certs, String diets, String sortOption, int page, int size) {

        // 1. Convert comma-separated strings to Lists
        List<String> certList = (certs != null && !certs.isBlank()) ? Arrays.asList(certs.split(",")) : null;
        List<String> dietList = (diets != null && !diets.isBlank()) ? Arrays.asList(diets.split(",")) : null;

        // 2. Determine Sorting Strategy
        Sort sort = Sort.unsorted();
        if (sortOption != null) {
            switch (sortOption.toLowerCase()) {
                case "price_asc":
                    sort = Sort.by(Sort.Direction.ASC, "basePrice");
                    break;
                case "price_desc":
                    sort = Sort.by(Sort.Direction.DESC, "basePrice");
                    break;
                case "best_selling":
                    sort = Sort.by(Sort.Direction.DESC, "salesCount");
                    break;
                case "newest":
                default:
                    sort = Sort.by(Sort.Direction.DESC, "createdAt");
                    break;
            }
        }

        Pageable pageable = PageRequest.of(page, size, sort);

        // 3. Build the Dynamic Specification
        Specification<Product> spec = ProductSpecification.filterProducts(
                category, search, minPrice, maxPrice, certList, dietList
        );

        // 4. Execute and Map to DTO
        return productRepository.findAll(spec, pageable).map(this::mapToDTO);
    }

    private ProductResponseDTO mapToDTO(Product product) {
        return new ProductResponseDTO(
                product.getProductCode(),
                product.getProductName(),
                product.getDescription(),
                product.getBrand(),
                product.getBasePrice(),
                product.getImageUrl(),
                product.isSeasonal(),
                product.isRecommended(),
                product.getRating(),
                product.getSalesCount(),
                product.getCertifications(),
                product.getDiets()
        );
    }
}
