/*
 * @ (#) Address.java    1.0     17/06/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.account.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

/*
 * @description:
 * @authors: Hao, Gia Tran
 * @version:     1.0
 * @created:    17/06/2026
 */

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@ToString(exclude = {})
@Builder

@Entity
@Table(name = "address")
public class Address {
    @Id
    private String addressId;
    private String street;
    private String zipCode;
    private String city;
    private String district;
}
