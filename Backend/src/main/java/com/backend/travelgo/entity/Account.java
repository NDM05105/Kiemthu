package com.backend.travelgo.entity;

import com.backend.travelgo.entity.enums.AccountRole;
import com.backend.travelgo.entity.enums.AccountStatus;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "accounts")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="account_id")
    Integer id;

    @Column(nullable = false, length = 255)
    String email;

    @Column(nullable = false, length = 255)
    String password;

    @Column(name = "is_admin_root")
    Boolean isAdminRoot = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    AccountRole role;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    LocalDateTime createdAt;

    @Column(name = "deleted_at")
    LocalDateTime deletedAt;

    @UpdateTimestamp
    @Column(name = "last_activity")
    LocalDateTime lastActivity;

    @Column(name = "point", columnDefinition = "INT DEFAULT 0")
    Integer point = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    AccountStatus status;

    @OneToOne(mappedBy = "account", cascade = CascadeType.ALL)
    Cart cart;

    @Column(name = "image_url")
    String imageURL;
}
