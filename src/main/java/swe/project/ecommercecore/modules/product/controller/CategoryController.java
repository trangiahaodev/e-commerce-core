/*
 * @ (#) CategoryController.java    1.0     17/07/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.product.controller;


/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    17/07/2026
 */

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import swe.project.ecommercecore.modules.product.dto.CategoryRequestDTO;
import swe.project.ecommercecore.modules.product.entity.Category;
import swe.project.ecommercecore.modules.product.repository.CategoryRepository;
import swe.project.ecommercecore.modules.product.service.CategoryService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {
    private final CategoryService categoryService;
    private final CategoryRepository categoryRepository;

    public CategoryController(CategoryService categoryService, CategoryRepository categoryRepository) {
        this.categoryService = categoryService;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping
    public ResponseEntity<List<Category>> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();
        return ResponseEntity.ok(categories);
    }

    @PostMapping
    public ResponseEntity<String> createNewCategory(@Valid @RequestBody CategoryRequestDTO categoryRequestDTO) {
        String newCategoryCode = categoryService.createCategory(categoryRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body("New category created: " + newCategoryCode);
    }

    @PutMapping("/{categoryCode}")
    public ResponseEntity<String> updateCategory(
            @PathVariable String categoryCode,
            @Valid @RequestBody CategoryRequestDTO categoryRequestDTO
    ) {
        categoryService.updateCategory(categoryCode, categoryRequestDTO);
        return ResponseEntity.status(HttpStatus.OK).body("Category updated successfully");
    }

    @DeleteMapping("/{categoryCode}")
    public ResponseEntity<String> deleteCategory(@PathVariable String categoryCode) {
        categoryService.deleteCategory(categoryCode);
        return ResponseEntity.ok("Category " + categoryCode + " deleted successfully");
    }
}
