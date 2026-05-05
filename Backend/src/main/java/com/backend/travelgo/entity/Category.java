package com.backend.travelgo.entity;

import com.backend.travelgo.entity.enums.CategoryStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "categories")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="category_id")
    Integer id;

    @Column(name = "category_name", nullable = false, unique = true)
    String categoryName;

    String description;

    @Enumerated(EnumType.ORDINAL)
    CategoryStatus status; // Enum: 0 - ẩn, 1 - hoạt động

    @Column(name = "created_at")
    LocalDateTime createdAt;

    @Column(name = "updated_at")
    LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    LocalDateTime deletedAt;

    @Column(name = "image_url")
    String imageURL;

    @OneToMany(mappedBy = "category")
    @JsonIgnore
    Set<Item> items;

    @OneToMany(mappedBy = "category")
    @JsonIgnore
    Set<Promotion> promotions;
}