package com.backend.travelgo.repository;

import com.backend.travelgo.entity.Category;
import com.backend.travelgo.entity.enums.CategoryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Integer> {

    //lấy ra tất cả các category đang active và deleteAt = null
    List<Category> findByStatusAndDeletedAtIsNull(CategoryStatus status);

    //kiểm tra xem 1 category có active và deleteAt = null không
    public boolean existsByIdAndDeletedAtIsNullAndStatus(Integer Id, CategoryStatus status);
}
