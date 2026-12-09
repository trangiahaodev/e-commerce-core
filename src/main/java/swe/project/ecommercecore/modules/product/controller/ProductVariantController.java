/*
 * @ (#) ProductVariantController.java    1.0     18/07/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.product.controller;


import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import swe.project.ecommercecore.modules.product.dto.VariantRequestDTO;
import swe.project.ecommercecore.modules.product.service.ProductVariantService;

/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    18/07/2026
 */

@RestController
@RequestMapping("/api/v1")
public class ProductVariantController {

    private final ProductVariantService productVariantService;

    public ProductVariantController(ProductVariantService productVariantService) {
        this.productVariantService = productVariantService;
    }

    // CREATE: Nested under the parent product
    // POST /api/v1/products/PRD-000001/variants
    @PostMapping("/products/{productCode}/variants")
    public ResponseEntity<String> createVariant(
            @PathVariable String productCode,
            @Valid @RequestBody VariantRequestDTO requestDTO) {

        String newSku = productVariantService.createVariant(productCode, requestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(newSku);
    }

    // UPDATE: Accessed directly via the unique SKU
    // PUT /api/v1/variants/PRD-000001-BLK-XL
    @PutMapping("/variants/{sku}")
    public ResponseEntity<Void> updateVariant(
            @PathVariable String sku,
            @Valid @RequestBody VariantRequestDTO requestDTO) {

        productVariantService.updateVariant(sku, requestDTO);

        return ResponseEntity.ok().build();
    }

    // DELETE: Accessed directly via the unique SKU
    // DELETE /api/v1/variants/PRD-000001-BLK-XL
    @DeleteMapping("/variants/{sku}")
    public ResponseEntity<Void> deleteVariant(@PathVariable String sku) {

        productVariantService.deleteVariant(sku);

        return ResponseEntity.ok().build();
    }
}
