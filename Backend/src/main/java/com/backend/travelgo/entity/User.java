package com.backend.travelgo.entity;

import com.backend.travelgo.entity.enums.AccountStatus;
import com.backend.travelgo.entity.enums.Rank;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.util.Set;

@Entity
@Table(name = "users")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    Integer id;

    @Column(length = 45, nullable = false)
    String username;

    @Column(length = 255)
    String fullname;

    @Column(name = "date_of_birth")
    LocalDate dateOfBirth;

    @Column(name = "phone_number", length = 20)
    String phoneNumber;

    // Quan hệ với bảng Account
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    Account account;

    // Quan hệ với bảng Promotion
    @ManyToMany
    @JsonBackReference
    @JoinTable(
            name = "user_promotions",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "promotion_id")
    )
    Set<Promotion> promotions;

    @OneToMany(mappedBy = "user")
    @JsonManagedReference
    Set<Order> orders;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_rank", nullable = false)
    Rank rank;

}
