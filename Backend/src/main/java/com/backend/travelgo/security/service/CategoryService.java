package com.backend.travelgo.security.service;

import com.backend.travelgo.entity.Category;
import com.backend.travelgo.entity.enums.CategoryStatus;
import com.backend.travelgo.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {
    @Autowired
    CategoryRepository repo;

    // lấy ra tất cả active category
    public List<Category> getAllActiveCategories() {
        List<Category> categories = repo.findByStatusAndDeletedAtIsNull(CategoryStatus.ACTIVE);
        return categories;
    }

    public boolean isActive(Integer id) {
        return repo.existsByIdAndDeletedAtIsNullAndStatus(id, CategoryStatus.ACTIVE);
    }
}
