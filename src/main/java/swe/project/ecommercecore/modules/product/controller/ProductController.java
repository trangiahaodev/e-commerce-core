/*
 * @ (#) ProductController.java    1.0     18/07/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.product.controller;


/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    18/07/2026
 */

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import swe.project.ecommercecore.modules.product.dto.ProductRequestDTO;
import swe.project.ecommercecore.modules.product.dto.ProductResponseDTO;
import swe.project.ecommercecore.modules.product.entity.Product;
import swe.project.ecommercecore.modules.product.service.ProductService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<List<ProductResponseDTO>> getAllProducts() {
        List<ProductResponseDTO> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/seasonal")
    public ResponseEntity<List<ProductResponseDTO>> getSeasonalProducts() {
        List<ProductResponseDTO> products = productService.getSeasonalProducts();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/recommended")
    public ResponseEntity<List<ProductResponseDTO>> getRecommendedProducts() {
        List<ProductResponseDTO> products = productService.getRecommendedProducts();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/top-rated")
    public ResponseEntity<List<ProductResponseDTO>> getTopRatedProducts() {
        List<ProductResponseDTO> products = productService.getTopRatedProducts();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/trending")
    public ResponseEntity<List<ProductResponseDTO>> getTrendingProducts() {
        List<ProductResponseDTO> products = productService.getTrendingProducts();
        return ResponseEntity.ok(products);
    }

    @PostMapping
    public ResponseEntity<String> createProduct(@Valid @RequestBody ProductRequestDTO productRequestDTO) {
        String newProductCode = productService.createProduct(productRequestDTO);

        // Returns 201 Created with the PRD-XXXX string in the body
        return ResponseEntity.status(HttpStatus.CREATED).body(newProductCode);
    }

    @PutMapping("/{productCode}")
    public ResponseEntity<Void> updateProduct(
            @PathVariable String productCode,
            @Valid @RequestBody ProductRequestDTO productRequestDTO) {

        productService.updateProduct(productCode, productRequestDTO);

        // Returns 200 OK with an empty body
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{productCode}")
    public ResponseEntity<Void> deleteProduct(@PathVariable String productCode) {
        productService.deleteProduct(productCode);

        // Returns 200 OK with an empty body
        return ResponseEntity.ok().build();
    }
}
