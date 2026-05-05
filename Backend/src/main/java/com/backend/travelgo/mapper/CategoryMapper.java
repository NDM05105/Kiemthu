package com.backend.travelgo.mapper;

import com.backend.travelgo.dto.response.CategoryResponse;
import com.backend.travelgo.entity.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {
    public CategoryResponse toCategoryResponse(Category entity) {
        if (entity == null)
            return null;
        CategoryResponse response = new CategoryResponse(
                entity.getId(), entity.getCategoryName(), entity.getDescription(), entity.getImageURL()
        );
        return response;
    }
}
