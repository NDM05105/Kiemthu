package com.backend.travelgo.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Set;

@Entity
@Table(name = "settings")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Setting {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "setting_id")
    Integer id;

    @Column(name = "company_name", length = 255)
    String companyName;

    @Column(name = "company_tax", length = 255)
    String companyTax;

    @Column(name = "company_address", columnDefinition = "TEXT")
    String companyAddress;

    @Column(name = "phone", length = 15)
    String phone;

    @Column(name = "company_email", length = 255)
    String companyEmail;

    @Column(name = "url_logo", length = 255)
    String urlLogo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    Account account;

    @ManyToMany
    @JoinTable(
            name = "admin_role_permissions", // bảng trung gian
            joinColumns = @JoinColumn(name = "admin_id"), // khóa ngoại tới Admin
            inverseJoinColumns = @JoinColumn(name = "permission_id") // khóa ngoại tới Permission
    )
    private Set<AdminPermission> permissions;
}
