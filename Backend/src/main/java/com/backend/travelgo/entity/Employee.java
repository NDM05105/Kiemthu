package com.backend.travelgo.entity;

import com.backend.travelgo.entity.enums.GenderGuider;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.util.Set;

@Entity
@Table(name = "employees")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "employee_id")
    Integer id;

    @Column(name = "full_name")
    String fullName;

    @Column(name = "phone_number")
    String phoneNumber;

    @Column(name = "date_of_birth")
    LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false)
    GenderGuider gender;

    // Quan hệ với bảng Account
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    Account account;

    @Column(name = "description")
    String description;

    @OneToMany(mappedBy = "employee")
    @JsonManagedReference
    @JsonIgnore
    @EqualsAndHashCode.Exclude
    Set<Content> contents;

    @OneToMany(mappedBy = "employee")
    @JsonManagedReference
    @JsonIgnore
    @EqualsAndHashCode.Exclude
    Set<Item> items;
}
