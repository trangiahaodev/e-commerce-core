/*
 * @ (#) ProductVariantService.java    1.0     18/07/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.product.service;


/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    18/07/2026
 */

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import swe.project.ecommercecore.modules.product.dto.VariantRequestDTO;
import swe.project.ecommercecore.modules.product.entity.Inventory;
import swe.project.ecommercecore.modules.product.entity.Product;
import swe.project.ecommercecore.modules.product.entity.ProductVariant;
import swe.project.ecommercecore.modules.product.repository.InventoryRepository;
import swe.project.ecommercecore.modules.product.repository.ProductRepository;
import swe.project.ecommercecore.modules.product.repository.ProductVariantRepository;
import swe.project.ecommercecore.utils.SkuGeneratorService;

import java.time.LocalDateTime;

@Service
public class ProductVariantService {
    private final ProductVariantRepository productVariantRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final SkuGeneratorService skuGeneratorService;

    public ProductVariantService(ProductVariantRepository productVariantRepository, ProductRepository productRepository, InventoryRepository inventoryRepository, SkuGeneratorService skuGeneratorService) {
        this.productVariantRepository = productVariantRepository;
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
        this.skuGeneratorService = skuGeneratorService;
    }

    @Transactional
    public String createVariant(String productCode, VariantRequestDTO variantRequestDTO) {
        // 1. Fetch the parent product
        Product product = productRepository.findByProductCode(productCode)
                .orElseThrow(() -> new RuntimeException("Parent product not found: " + productCode));

        // 2. Generate the SKU
        String sku = skuGeneratorService.generateSku(productCode, variantRequestDTO.getAttributes());

        // 3. Fast-fail if this exact variation already exists
        if (productVariantRepository.findBySku(sku).isPresent()) {
            throw new IllegalArgumentException("A variant with this attribute combination already exists (SKU: " + sku + ").");
        }

        // 4. Map and save the ProductVariant
        ProductVariant variant = new ProductVariant();
        variant.setSku(sku);
        variant.setProduct(product);
        variant.setPrice(variantRequestDTO.getPrice());
        variant.setAttributes(variantRequestDTO.getAttributes()); // JSONB mapping
        variant.setActive(variantRequestDTO.isActive());

        ProductVariant savedVariant = productVariantRepository.save(variant);

        // 5. Initialize the Inventory
        Inventory inventory = new Inventory();
        inventory.setProductVariant(savedVariant);
        inventory.setAvailableQuantity(variantRequestDTO.getInitialStockQuantity());
        inventory.setReservedQuantity(0);

        inventoryRepository.save(inventory);

        return savedVariant.getSku();
    }

    @Transactional
    public void updateVariant(String sku, VariantRequestDTO variantRequestDTO) {
        ProductVariant variant = productVariantRepository.findBySku(sku)
                .orElseThrow(() -> new RuntimeException("Variant not found: " + sku));

        // We do NOT update the productCode or SKU here
        variant.setPrice(variantRequestDTO.getPrice());
        variant.setAttributes(variantRequestDTO.getAttributes());
        variant.setActive(variantRequestDTO.isActive());

        productVariantRepository.save(variant);
    }

    @Transactional
    public void deleteVariant(String sku) {
        ProductVariant variant = productVariantRepository.findBySku(sku)
                .orElseThrow(() -> new RuntimeException("Variant not found: " + sku));

        // Soft delete
        variant.setActive(false);
        variant.setDeletedAt(LocalDateTime.now());

        productVariantRepository.save(variant);
    }
}






























