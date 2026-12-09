/*
 * @ (#) ProductSpecification.java    1.0     14/08/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.product.repository;


import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import swe.project.ecommercecore.modules.product.entity.Category;
import swe.project.ecommercecore.modules.product.entity.Product;

import java.util.ArrayList;
import java.util.List;

/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    14/08/2026
 */
public class ProductSpecification {
    public static Specification<Product> filterProducts(
            String category, String search, Double minPrice, Double maxPrice, List<String> certs, List<String> diets) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Always enforce active, non-deleted products
            predicates.add(cb.isTrue(root.get("isActive")));
            predicates.add(cb.isNull(root.get("deletedAt")));

            // Category Filter (Joining the Category table to match the slug)
            if (category != null && !category.isBlank()) {
                Join<Product, Category> categoryJoin = root.join("category");
                predicates.add(cb.equal(categoryJoin.get("slug"), category));
            }

            // Search Query (ILIKE on name or description)
            if (search != null && !search.isBlank()) {
                String searchPattern = "%" + search.toLowerCase() + "%";
                Predicate nameMatch = cb.like(cb.lower(root.get("productName")), searchPattern);
                Predicate descMatch = cb.like(cb.lower(root.get("description")), searchPattern);
                predicates.add(cb.or(nameMatch, descMatch));
            }

            // Price Range
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("basePrice"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("basePrice"), maxPrice));
            }

            // Certifications
            if (certs != null && !certs.isEmpty()) {
                Join<Product, String> certsJoin = root.join("certifications");
                predicates.add(certsJoin.in(certs));
            }

            // Dietary Preferences
            if (diets != null && !diets.isEmpty()) {
                Join<Product, String> dietsJoin = root.join("diets");
                predicates.add(dietsJoin.in(diets));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
