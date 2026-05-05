package com.backend.travelgo.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.backend.travelgo.security.service.VNPayService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/vnpay-payment")
public class VNPayController {

    @Autowired
    VNPayService vnPayService;

    @GetMapping("/submitOrder")
    public ResponseEntity<Map<String, String>> submidOrder(@RequestParam("amount") int orderTotal,
            @RequestParam("orderInfo") String orderInfo,
            HttpServletRequest request) {
        String baseUrl = "http://127.0.0.1:5500";
        String vnpayUrl = vnPayService.createOrder(orderTotal, orderInfo, baseUrl);
        Map<String, String> response = new HashMap<>();
        response.put("paymentURL", vnpayUrl);
        return ResponseEntity.ok(response);
    }
}
