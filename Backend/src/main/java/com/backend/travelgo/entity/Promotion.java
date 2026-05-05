package com.backend.travelgo.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.Set;
import java.time.LocalDate;

@Entity
@Table(
        name = "promotions",
        uniqueConstraints = @UniqueConstraint(columnNames = "code")
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Promotion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "promotion_id")
    Integer id;

    @Column(name = "percent_decrease")
    Double percentDecrease; // phần trăm giảm giá

    @Column(name = "code", unique = true)
    String code; // mã voucher

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    @JsonBackReference
    Category category; // khuyến mãi áp dụng cho category nào (nếu có)

    @Column(name = "start_date")
    LocalDate startDate;

    @Column(name = "end_date")
    LocalDate endDate;

    @Column(name = "title", length = 50)
    String title;

    @Column(name = "description", length = 255)
    String description;

    @ManyToMany(mappedBy = "promotions")
    @JsonBackReference
    Set<User> users;

    @Column(name = "deleted_at")
    LocalDateTime deletedAt;
}