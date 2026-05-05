package com.backend.travelgo.controller;

import com.backend.travelgo.config.APIResponse;
import com.backend.travelgo.dto.request.OrderRequest;
import com.backend.travelgo.dto.response.OrderResponse;
import com.backend.travelgo.entity.Order;
import com.backend.travelgo.entity.User;
import com.backend.travelgo.mapper.OrderMapper;
import com.backend.travelgo.security.service.ItemService;
import com.backend.travelgo.security.service.OrderService;
import com.backend.travelgo.security.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    OrderService service;

    @Autowired
    UserService userService;

    @Autowired
    ItemService itemService;

    @Autowired
    OrderMapper mapper;

    // đặt tour
    @PostMapping
    public APIResponse<String> bookTour(@RequestBody OrderRequest request) {
        try {
            service.bookTour(request.getItemId(), request.getAccountId(), request.getAmountTicket(),
                    request.getAddress());
            return APIResponse.success("Đặt tour thành công!");
        } catch (Exception e) {
            return APIResponse.error(e.getMessage());
        }
    }

    // lấy danh sách order theo account id
    @GetMapping("/account/{accountId}")
    public ResponseEntity<?> getAllOrderByUserId(@PathVariable Integer accountId) {
        try {
            User user = userService.getUserByAccountId(accountId);
            List<Order> orders = service.getAllByUserId(user.getId());
            if (orders.isEmpty())
                return ResponseEntity.noContent().build();
            else {
                List<OrderResponse> responses = orders.stream().map((order) -> mapper.toOrderResponse(order))
                        .collect(Collectors.toList());
                Collections.reverse(responses);
                return ResponseEntity.ok(responses);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // lấy danh sách order theo account id phân trang
    @GetMapping("/v2/account/{accountId}")
    public ResponseEntity<?> getAllOrderByUserIdV2(
            @PathVariable Integer accountId,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        try {
            User user = userService.getUserByAccountId(accountId);
            Pageable pageable = PageRequest.of(page, size, Sort.by("date").descending());

            Page<Order> orders = service.getAllByUserId(user.getId(), pageable);
            if (orders.isEmpty()) {
                return ResponseEntity.noContent().build();
            }

            Page<OrderResponse> dtoPage = orders.map(mapper::toOrderResponse);
            return ResponseEntity.ok(dtoPage);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

}
