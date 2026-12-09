/*
 * @ (#) UserProfile.java    1.0     17/06/2026
 * Copyright (c) 2026 IUH. All rights reserved.
 */

package swe.project.ecommercecore.modules.account.entity;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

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
@ToString(exclude = {"user", "address"})
@Builder

@Entity
@Table(name = "user_profile")
public class UserProfile {
    @Id
    private String userId;

    @OneToOne
    @MapsId // Báo cho Hibernate biết: "Hãy lấy ID của User đập vào làm ID của UserProfile luôn" (Shared Primary Key)
    @JoinColumn(name = "user_id")
    private User user;
    private String fullName;

    @ElementCollection
    @CollectionTable(name = "phone_numbers", joinColumns = @JoinColumn(name = "user_id"))
    private List<String> phoneNumbers;

    private LocalDate dob;

    @ManyToOne
    @JoinColumn(name = "address_id")
    private Address address;
    private String avatar;

}
