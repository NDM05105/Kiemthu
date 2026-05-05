package com.backend.travelgo.entity;

import com.backend.travelgo.entity.enums.ContentStatus;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "contents")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Content {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="content_id")
    Integer id;

    String title;

    @Column(columnDefinition = "LONGTEXT")
    String content;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id")
    @JsonBackReference
    Employee employee; // người viết bài

    @Column(name = "created_at")
    LocalDateTime createdAt;

    @Column(name = "published_at")
    LocalDateTime publishedAt;

    @Enumerated(EnumType.ORDINAL)
    ContentStatus status; // đã xuất bản/ nháp/ ẩn: 0/1/2

    @Column(name = "deleted_at")
    LocalDateTime deletedAt;

    @Column(name = "image_url")
    String imageURL;
}