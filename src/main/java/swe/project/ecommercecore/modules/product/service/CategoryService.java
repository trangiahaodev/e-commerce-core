/*
 * @ (#) CategoryService.java    1.0     15/07/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.product.service;


/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    15/07/2026
 */

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import swe.project.ecommercecore.modules.product.dto.CategoryRequestDTO;
import swe.project.ecommercecore.modules.product.entity.Category;
import swe.project.ecommercecore.modules.product.repository.CategoryRepository;
import swe.project.ecommercecore.utils.CategoryCodeGeneratorService;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryCodeGeneratorService categoryCodeGeneratorService;

    public CategoryService(CategoryRepository categoryRepository, CategoryCodeGeneratorService categoryCodeGeneratorService) {
        this.categoryRepository = categoryRepository;
        this.categoryCodeGeneratorService = categoryCodeGeneratorService;
    }

    @Transactional
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Transactional
    public String createCategory(CategoryRequestDTO categoryRequestDTO) {
        // 1. Generate the new code using Redis String Template
        String newCategoryCode = categoryCodeGeneratorService.generateCategoryCode();

        // 2. Map the basic fields
        Category category = new Category();
        category.setCategoryCode(newCategoryCode);
        category.setCategoryName(categoryRequestDTO.getCategoryName());
        category.setSlug(categoryRequestDTO.getSlug());
        category.setActive(categoryRequestDTO.isActive());

        // 3. Map the Parent Category
        if (categoryRequestDTO.getParentCategoryCode() != null && !categoryRequestDTO.getParentCategoryCode().isBlank()) {
            Category parent = categoryRepository.findByCategoryCode(categoryRequestDTO.getParentCategoryCode());
            if (parent == null)
                throw new RuntimeException("Parent category not found");

            category.setParentCategory(parent);
        }

        categoryRepository.save(category);

        return category.getCategoryCode();
    }

    @Transactional
    public void updateCategory(String categoryCode, CategoryRequestDTO categoryRequestDTO) {
        // 1. Find the existing category in DB
        Category category = categoryRepository.findByCategoryCode(categoryCode);
        if (category == null) {
            throw new RuntimeException("Category not found: " + categoryCode);
        }

        // 2. Update basic fields
        category.setCategoryName(categoryRequestDTO.getCategoryName());
        category.setSlug(categoryRequestDTO.getSlug());
        category.setActive(categoryRequestDTO.isActive());

        // 3. Handle the Parent Category restructuring safely
        String newParentCode = categoryRequestDTO.getParentCategoryCode();

        if (newParentCode == null) {
            // Scenario A: Do nothing. The frontend omitted the field, so keep the current parent.
        }
        else if (newParentCode.isBlank()) {
            // Scenario B: The frontend sent an empty string explicitly to remove the parent.
            category.setParentCategory(null);
        }
        else {
            // Scenario C: The frontend sent a specific code.

            // Security check: Prevent self-referencing loop
            if (categoryCode.equals(newParentCode)) {
                throw new IllegalArgumentException("A category cannot be its own parent.");
            }

            // Optimization: Get the current parent code (safely avoiding NullPointerExceptions)
            String currentParentCode = (category.getParentCategory() != null)
                    ? category.getParentCategory().getCategoryCode()
                    : null;

            // Only hit the database if the parent is ACTUALLY changing
            if (!newParentCode.equals(currentParentCode)) {
                Category newParent = categoryRepository.findByCategoryCode(newParentCode);
                if (newParent == null) {
                    throw new RuntimeException("Parent category not found: " + newParentCode);
                }
                category.setParentCategory(newParent);
            }
        }

        // 4. Save updates
        categoryRepository.save(category);
    }

    @Transactional
    public void deleteCategory(String categoryCode) {
        Category category = categoryRepository.findByCategoryCode(categoryCode);
        if (category == null) {
            throw new RuntimeException("Category not found: " + categoryCode);
        }

        // Safeguard: Prevent deleting parents with active children
        if (category.getSubCategories() != null && !category.getSubCategories().isEmpty()) {
            throw new IllegalStateException("Cannot delete a category that contains sub-categories.");
        }

        // The Soft Delete
        category.setActive(false);
        category.setDeletedAt(LocalDateTime.now());

        categoryRepository.save(category);
    }
}
