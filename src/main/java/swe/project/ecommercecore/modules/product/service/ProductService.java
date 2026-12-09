/*
 * @ (#) ProductService.java    1.0     18/07/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.product.service;


/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    18/07/2026
 */

import jakarta.transaction.Transactional;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import swe.project.ecommercecore.modules.product.dto.ProductRequestDTO;
import swe.project.ecommercecore.modules.product.dto.ProductResponseDTO;
import swe.project.ecommercecore.modules.product.entity.Category;
import swe.project.ecommercecore.modules.product.entity.Product;
import swe.project.ecommercecore.modules.product.repository.CategoryRepository;
import swe.project.ecommercecore.modules.product.repository.ProductRepository;
import swe.project.ecommercecore.utils.ProductCodeGeneratorService;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final ProductCodeGeneratorService productCodeGeneratorService;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, ProductCodeGeneratorService productCodeGeneratorService, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.productCodeGeneratorService = productCodeGeneratorService;
        this.categoryRepository = categoryRepository;
    }

    private ProductResponseDTO mapToDTO(Product product) {
        return ProductResponseDTO.builder()
                .productCode(product.getProductCode())
                .productName(product.getProductName())
                .description(product.getDescription())
                .brand(product.getBrand())
                .basePrice(product.getBasePrice())
                .imageUrl(product.getImageUrl())
                .isSeasonal(product.isSeasonal())
                .isRecommended(product.isRecommended())
                .rating(product.getRating())
                .salesCount(product.getSalesCount())
                .build();
    }

    @Transactional
    public List<ProductResponseDTO> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Transactional
    public List<ProductResponseDTO> getSeasonalProducts() {
        return productRepository.findByIsActiveTrueAndIsSeasonalTrue()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Transactional
    public List<ProductResponseDTO> getRecommendedProducts() {
        return productRepository.findByIsActiveTrueAndIsRecommendedTrue()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Transactional
    public List<ProductResponseDTO> getTopRatedProducts() {
        return productRepository.findTopRatedProducts(PageRequest.of(0, 8))
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Transactional
    public List<ProductResponseDTO> getTrendingProducts() {
        return productRepository.findTrendingProducts(PageRequest.of(0, 8))
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Transactional
    public String createProduct(ProductRequestDTO productRequestDTO) {
        // 1. Generate the new code using Redis String Template
        String newProductCode = productCodeGeneratorService.generateProductCode();

        // 2. Mapping basic fields
        Product product = new Product();
        product.setProductCode(newProductCode);
        product.setProductName(productRequestDTO.getProductName());
        product.setDescription(productRequestDTO.getDescription());
        product.setBrand(productRequestDTO.getBrand());
        product.setBasePrice(productRequestDTO.getBasePrice());

        // 3. Mapping Category where each product belongs to
        String categoryCode = productRequestDTO.getCategoryCode();
        Category category = categoryRepository.findByCategoryCode(categoryCode);

        // Fast-fail if the admin provided a category code that doesn't exist in the DB
        if (category == null) {
            throw new IllegalArgumentException("Category not found: " + categoryCode + ". A product must belong to a valid category.");
        }
        product.setCategory(category);

        return productRepository.save(product).getProductCode();
    }

    @Transactional
    public void updateProduct(String productCode, ProductRequestDTO productRequestDTO) {
        // 1. Fetch existing product
        Product product = productRepository.findByProductCode(productCode)
                .orElseThrow(() -> new RuntimeException("Product not found: " + productCode));

        // 2. Mapping basic fields
        product.setProductName(productRequestDTO.getProductName());
        product.setDescription(productRequestDTO.getDescription());
        product.setBrand(productRequestDTO.getBrand());
        product.setBasePrice(productRequestDTO.getBasePrice());

        // 3. Handle Category updates
        String newCategoryCode = productRequestDTO.getCategoryCode();
        String currentCategoryCode = (product.getCategory() != null)
                ? product.getCategory().getCategoryCode()
                : null;

        // Only query the database if the category is actually changing
        if (!newCategoryCode.equals(currentCategoryCode)) {
            Category newCategory = categoryRepository.findByCategoryCode(newCategoryCode);
            if (newCategory == null) {
                throw new IllegalArgumentException("Category not found: " + newCategoryCode);
            }
            product.setCategory(newCategory);
        }

        // 4. Save updates
        productRepository.save(product);
    }

    @Transactional
    public void deleteProduct(String productCode) {
        // 1. Fetch existing product
        Product product = productRepository.findByProductCode(productCode)
                .orElseThrow(() -> new RuntimeException("Product not found: " + productCode));

        // 2. Soft Delete
        product.setActive(false);
        product.setDeletedAt(LocalDateTime.now());

        // 3. Save change
        productRepository.save(product);
    }
}

























