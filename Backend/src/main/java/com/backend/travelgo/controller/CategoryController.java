package com.backend.travelgo.controller;

import com.backend.travelgo.config.APIResponse;
import com.backend.travelgo.dto.response.CategoryResponse;
import com.backend.travelgo.entity.Category;
import com.backend.travelgo.mapper.CategoryMapper;
import com.backend.travelgo.security.service.CategoryService;
import com.backend.travelgo.security.service.ItemService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    @Autowired
    CategoryService service;

    @Autowired
    ItemService itemService;

    @Autowired
    CategoryMapper mapper;

    // lấy tất cả category đang active, chưa bị xóa
    // kiểm tra xem category đó có item nào đang active và chưa bị xóa không
    // trả về
    @GetMapping()
    public APIResponse<List<CategoryResponse>> getAllActiveCategories() {
        List<Category> categories = service.getAllActiveCategories();
        if (categories.isEmpty())
            return APIResponse.error("No categories found!");
        else {
            List<CategoryResponse> response = categories.stream()
                    .filter(category -> itemService.existActiveItemsByCategoryId(category.getId()))
                    .map(mapper::toCategoryResponse)
                    .toList();
            return APIResponse.success(response);
        }
    }
}
