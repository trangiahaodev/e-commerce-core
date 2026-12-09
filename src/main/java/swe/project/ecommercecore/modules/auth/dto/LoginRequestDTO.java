/*
 * @ (#) LoginRequestDTO.java    1.0     22/06/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.auth.dto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    22/06/2026
 */
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class LoginRequestDTO {
    @NotBlank(message = "Email cannot be empty")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password cannot be empty")
    private String password;
}
