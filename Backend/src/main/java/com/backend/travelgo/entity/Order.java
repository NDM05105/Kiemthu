package com.backend.travelgo.entity;

import com.backend.travelgo.entity.enums.OrderStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    Integer id;

    @CreationTimestamp
    @Column(name = "date")
    LocalDateTime date;

    // Mỗi order chỉ thuộc về 1 item
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id")
    @JsonIgnore
    @EqualsAndHashCode.Exclude
    private Item item;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonIgnore // tránh vòng lặp user-order
    @EqualsAndHashCode.Exclude
    private User user;

    @Enumerated(EnumType.ORDINAL)
    OrderStatus status;

    @Column(name = "amount_ticket")
    Integer amountTicket;

    @Column(name = "deleted_at")
    LocalDateTime deletedAt;

    @Column(name = "address")
    String address;
}
