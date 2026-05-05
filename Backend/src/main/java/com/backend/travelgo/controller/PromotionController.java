package com.backend.travelgo.controller;

import com.backend.travelgo.entity.Promotion;
import com.backend.travelgo.security.service.PromotionService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/promotions")
public class PromotionController {

    @Autowired
    PromotionService service;

    @GetMapping("/account/{accountId}")
    public ResponseEntity<?> getAllByUserId(@PathVariable Integer accountId) {
        try {
            List<Promotion> promotions = service.getAllByAccountId(accountId);
            if (promotions.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT).body("Danh sách trống");
            } else {
                return ResponseEntity.ok(promotions);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }

    }

    @GetMapping("/account/{accountId}/code/{code}")
    public ResponseEntity<?> getVoucher(@PathVariable Integer accountId, @PathVariable String code) {
        try {
            Promotion promotion = service.usePromotion(code, accountId);
            return ResponseEntity.ok(promotion);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }

    }

    @DeleteMapping("/{promotionId}/account/{accountId}")
    public ResponseEntity<?> deleteUser(@PathVariable Integer accountId, @PathVariable Integer promotionId) {
        try {
            service.deleteUserInPromotion(accountId, promotionId);
            return ResponseEntity.ok(Map.of("message", "Xoá thành công"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
