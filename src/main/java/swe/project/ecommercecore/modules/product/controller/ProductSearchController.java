/*
 * @ (#) ProductSearchController.java    1.0     14/08/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.product.controller;


/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    14/08/2026
 */

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import swe.project.ecommercecore.modules.product.dto.ProductResponseDTO;
import swe.project.ecommercecore.modules.product.service.ProductSearchService;

@RestController
@RequestMapping("/api/v1/products")
public class ProductSearchController {
    private final ProductSearchService searchService;

    public ProductSearchController(ProductSearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/search")
    public ResponseEntity<Page<ProductResponseDTO>> searchProducts(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search,
            @RequestParam(required = false, defaultValue = "0") Double minPrice,
            @RequestParam(required = false, defaultValue = "1000000") Double maxPrice,
            @RequestParam(required = false) String certs,
            @RequestParam(required = false) String diets,
            @RequestParam(required = false, defaultValue = "newest") String sort,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "24") int size) {

        Page<ProductResponseDTO> result = searchService.searchProducts(
                category, search, minPrice, maxPrice, certs, diets, sort, page, size
        );

        return ResponseEntity.ok(result);
    }
}
