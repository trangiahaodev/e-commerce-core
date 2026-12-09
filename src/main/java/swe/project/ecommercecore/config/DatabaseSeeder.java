package swe.project.ecommercecore.config;

import swe.project.ecommercecore.modules.product.dto.seed.SeedCategoryDto;
import swe.project.ecommercecore.modules.product.entity.Category;
import swe.project.ecommercecore.modules.product.entity.Inventory;
import swe.project.ecommercecore.modules.product.entity.Product;
import swe.project.ecommercecore.modules.product.entity.ProductVariant;
import swe.project.ecommercecore.modules.product.repository.CategoryRepository;
import swe.project.ecommercecore.modules.product.repository.InventoryRepository;
import swe.project.ecommercecore.modules.product.repository.ProductRepository;
import swe.project.ecommercecore.utils.CategoryCodeGeneratorService;
import swe.project.ecommercecore.utils.ProductCodeGeneratorService;
import swe.project.ecommercecore.utils.SkuGeneratorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class DatabaseSeeder implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final InventoryRepository inventoryRepository;
    private final ObjectMapper objectMapper;
    private final ResourceLoader resourceLoader;

    private final CategoryCodeGeneratorService categoryCodeGeneratorService;
    private final ProductCodeGeneratorService productCodeGeneratorService;
    private final SkuGeneratorService skuGeneratorService;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (productRepository.count() > 0) {
            log.info("Database already contains product data. Skipping seeder.");
            return;
        }

        log.info("Seeding GreenHarvest database with initial catalog data...");

        Resource resource = resourceLoader.getResource("classpath:data/seed-products.json");
        try (InputStream inputStream = resource.getInputStream()) {
            List<SeedCategoryDto> categories = objectMapper.readValue(
                    inputStream,
                    new TypeReference<>() {}
            );

            for (SeedCategoryDto categoryDto : categories) {
                Category category = new Category();
                category.setCategoryName(categoryDto.categoryName());
                category.setCategoryCode(categoryCodeGeneratorService.generateCategoryCode());
                category.setSlug(categoryDto.categoryName().toLowerCase().replace(" & ", "-").replace(" ", "-"));
                category.setActive(true);

                category = categoryRepository.save(category);

                for (var prodDto : categoryDto.products()) {
                    Product product = new Product();
                    product.setProductName(prodDto.name());
                    product.setProductCode(productCodeGeneratorService.generateProductCode());
                    product.setDescription(prodDto.description());
                    product.setBrand(prodDto.brand());
                    product.setImageUrl(prodDto.imageUrl());

                    product.setSeasonal(prodDto.isSeasonal());
                    product.setRecommended(prodDto.isRecommended());
                    product.setRating(prodDto.rating());
                    product.setSalesCount(prodDto.salesCount());

                    product.setCertifications(prodDto.certifications() != null ? prodDto.certifications() : new ArrayList<>());
                    product.setDiets(prodDto.diets() != null ? prodDto.diets() : new ArrayList<>());

                    product.setCreatedAt(LocalDateTime.now());
                    product.setActive(true);
                    product.setCategory(category);

                    product.setVariants(new ArrayList<>());
                    List<Inventory> inventoriesToSave = new ArrayList<>();

                    // Track the lowest price for the Product's base_price
                    double lowestPrice = Double.MAX_VALUE;

                    for (var varDto : prodDto.variants()) {
                        ProductVariant variant = new ProductVariant();
                        double variantPrice = varDto.price().doubleValue();

                        variant.setPrice(variantPrice);
                        variant.setActive(true);

                        if (variantPrice < lowestPrice) {
                            lowestPrice = variantPrice;
                        }

                        variant.setAttributes(varDto.attributes());

                        // Generate SKU using the custom service and the newly wrapped map
                        variant.setSku(skuGeneratorService.generateSku(product.getProductCode(), variant.getAttributes()));

                        variant.setProduct(product);
                        product.getVariants().add(variant);

                        Inventory inventory = new Inventory();
                        inventory.setAvailableQuantity(varDto.stockQuantity());
                        inventory.setReservedQuantity(0);
                        inventory.setProductVariant(variant);

                        inventoriesToSave.add(inventory);
                    }

                    // Assign the calculated base price
                    product.setBasePrice(lowestPrice == Double.MAX_VALUE ? 0.0 : lowestPrice);

                    productRepository.save(product);
                    inventoryRepository.saveAll(inventoriesToSave);
                }
            }
            log.info("Database seeding completed successfully!");
        } catch (Exception e) {
            log.error("Failed to seed database: {}", e.getMessage(), e);
        }
    }
}