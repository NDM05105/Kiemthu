package com.backend.travelgo.controller;

import com.backend.travelgo.dto.response.FavoriteTourResponse;
import com.backend.travelgo.entity.Item;
import com.backend.travelgo.mapper.ItemMapper;
import com.backend.travelgo.security.service.CartService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/carts")
public class CartController {

    @Autowired
    CartService service;

    @Autowired
    ItemMapper itemMapper;

    @PostMapping("/item/{itemId}/account/{accountId}")
    public ResponseEntity<?> addToCart(@PathVariable Integer itemId, @PathVariable Integer accountId) {
        try {
            service.addItemToCart(accountId, itemId);
            return ResponseEntity.status(HttpStatus.CREATED).body("Đã thêm tour vào danh mục yêu thích");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/items/{accountId}")
    public ResponseEntity<?> getItemsInCart(@PathVariable Integer accountId) {
        try {
            List<FavoriteTourResponse> items = service.getItemsByCart(accountId)
                    .stream()
                    .map(itemMapper::itemInCartResponse)
                    .toList();
            return ResponseEntity.ok(items);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @DeleteMapping("/item/{itemId}/account/{accountId}")
    public ResponseEntity<?> deleteItemInCart(@PathVariable Integer accountId, @PathVariable Integer itemId) {
        try {
            service.removeItemFromCart(accountId, itemId);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping
    public String cart() {
        return "cartsssssss";
    }
}
