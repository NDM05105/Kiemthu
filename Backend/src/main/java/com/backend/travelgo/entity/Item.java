package com.backend.travelgo.entity;

import com.backend.travelgo.entity.enums.ItemStatus;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.vladmihalcea.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "items")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Item {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="item_id")
    Integer id;

    // Danh mục tour
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    @JsonBackReference
    Category category;

    // Hướng dẫn viên phụ trách tour
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id")
    @JsonBackReference
    Employee employee;

    @Column(name = "title_tour")
    String titleTour;

    @Column(name = "description", columnDefinition = "TEXT")
    String description;

    // Ngày bắt đầu và kết thúc tour
    @Column(name = "date_tour")
    LocalDate dateTour;

    @Column(name = "date_end_tour")
    LocalDate dateEndTour;

    @Column(name = "located")
    String located;

    // Phương tiện di chuyển
    @Column(name = "vehicle", length = 50)
    String vehicle;

    // Giá gốc (để so sánh, ví dụ hiển thị giảm giá)
    @Column(name = "comparating_price", precision = 10, scale = 2)
    BigDecimal comparatingPrice;

    // Giảm giá (nếu có)
    @Column(name = "discount")
    Float discount;

    // Giá tour hiện tại
    @Column(name = "price", precision = 10, scale = 2)
    BigDecimal price;

    // Tổng số lượng vé
    @Column(name = "total")
    Integer total;

    // Trạng thái tour: Ẩn / Hiện / Trong thùng rác
    @Enumerated(EnumType.ORDINAL) // nếu DB là INT
    @Column(name = "status")
    private ItemStatus status;

    @CreationTimestamp
    @Column(name = "created_at")
    LocalDateTime createdAt;

    @Column(name = "deleted_at")
    LocalDateTime deletedAt;

    @Type(value = JsonType.class)
    @Column(name="image_urls", columnDefinition = "json")
    List<String> images;

    @ManyToMany(mappedBy = "items")
    @JsonBackReference
    Set<Cart> carts;

    @OneToMany(mappedBy = "item")
    @JsonManagedReference
    Set<Order> orders;

}