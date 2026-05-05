package com.backend.travelgo.repository;

import com.backend.travelgo.entity.Content;
import com.backend.travelgo.entity.enums.ContentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ContentRepository extends JpaRepository<Content, Integer> {
    // Lấy 3 tin tức mới nhất
    @Query("SELECT c FROM Content c WHERE c.status = :status AND c.deletedAt IS NULL ORDER BY c.publishedAt DESC")
    List<Content> findTop3ByStatusAndDeletedAtIsNull(ContentStatus status, org.springframework.data.domain.Pageable pageable);

    // Lấy tất cả tin tức đã xuất bản
    @Query("SELECT c FROM Content c WHERE c.status = :status AND c.deletedAt IS NULL ORDER BY c.publishedAt DESC")
    List<Content> findAllPublished(ContentStatus status);
    List<Content> findAllContentByStatusAndDeletedAtIsNull(ContentStatus status);
    Optional<Content> findByIdAndStatusAndDeletedAtIsNull(Integer id, ContentStatus status);
}
