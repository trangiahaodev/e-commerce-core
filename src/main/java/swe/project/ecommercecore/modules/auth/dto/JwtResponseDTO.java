/*
 * @ (#) JwtReponseDTO.java    1.0     01/07/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.auth.dto;


/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    01/07/2026
 */

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JwtResponseDTO {
    private String accessToken;
    private String refreshToken;
    private final String tokenType = "Bearer";

    public JwtResponseDTO(String accessToken, String refreshToken, String tokenType) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
    }
}
