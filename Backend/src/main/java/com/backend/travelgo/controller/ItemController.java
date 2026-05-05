package com.backend.travelgo.controller;

import com.backend.travelgo.config.APIResponse;
import com.backend.travelgo.dto.response.ItemResponse;
import com.backend.travelgo.entity.Account;
import com.backend.travelgo.entity.Item;
import com.backend.travelgo.mapper.ItemMapper;
import com.backend.travelgo.security.service.CategoryService;
import com.backend.travelgo.security.service.ItemService;
import com.backend.travelgo.security.service.OrderService;
import com.backend.travelgo.security.service.TourService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/items")
public class ItemController {

    @Autowired
    ItemService service;

    @Autowired
    OrderService orderService;

    @Autowired
    CategoryService categoryService;

    @Autowired
    ItemMapper mapper;

    // lấy tất cả active item theo category_id
    @GetMapping("/category/{categoryId}")
    public APIResponse<List<ItemResponse>> getItemsByCategory(@PathVariable Integer categoryId) {
        if (categoryService.isActive(categoryId)) {
            List<Item> items = service.getItemByCategoryId(categoryId);
            if (items.isEmpty())
                return APIResponse.error("Không còn tour!");
            else {
                List<ItemResponse> response = items.stream().map(item -> {
                    ItemResponse res = mapper.toItemResponse(item);
                    res.setAvailableTickets(service.availableTicket(item.getId(), item.getTotal()));
                    return res;
                }).toList();
                return APIResponse.success(response);
            }
        } else {
            return APIResponse.notFound();
        }
    }

    // lấy chi tiết 1 item theo id
    @GetMapping("/{id}")
    public APIResponse<ItemResponse> getDetailItem(@PathVariable Integer id) {
        try {
            // lấy item theo id
            Item item = service.getDetailItem(id);
            Integer availableTicket = service.availableTicket(id, item.getTotal());
            if (item.getEmployee() != null) {
                return APIResponse.success(
                        mapper.toItemResponse(item, availableTicket, item.getEmployee().getAccount().getImageURL()));
            } else {
                return APIResponse.success(mapper.toItemResponse(item, availableTicket, null));
            }
        } catch (Exception e) {
            return APIResponse.error(e.getMessage());
        }
    }
}
