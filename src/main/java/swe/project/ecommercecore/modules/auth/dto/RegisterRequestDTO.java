/*
 * @ (#) RegisterRequest.java    1.0     18/06/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.auth.dto;


import lombok.*;

/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    18/06/2026
 */

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class RegisterRequestDTO {
    // Thuộc về bảng User
    private String email;
    private String password;

    // Thuộc về bảng UserProfile
    private String fullName;
    private String phone;
}
