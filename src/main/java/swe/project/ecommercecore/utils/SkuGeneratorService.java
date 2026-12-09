/*
 * @ (#) SkuGeneratorService.java    1.0     15/07/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.utils;


/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    15/07/2026
 */

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.TreeMap;

@Service
public class SkuGeneratorService {
    public String generateSku(String productCode, Map<String, Object> attributes) {
        if (attributes == null || attributes.isEmpty()) {
            return productCode;
        }

        // 1. TreeMap automatically sorts keys alphabetically
        TreeMap<String, Object> sortedAttributes = new TreeMap<>(attributes);

        // 2. String builder
        StringBuilder skuBuilder = new StringBuilder(productCode);

        // 3. Iterate through the sorted map and append values
        sortedAttributes.forEach((key, value) -> {
            // Convert to string safely, uppercase it, and strip any spaces
            String formattedValue = String.valueOf(value).toUpperCase().replaceAll("\\s+", "");

            // Append a hyphen and the value
            skuBuilder.append("-").append(formattedValue);
        });

        return skuBuilder.toString();
    }
}
