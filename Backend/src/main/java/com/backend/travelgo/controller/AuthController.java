package com.backend.travelgo.controller;

import com.backend.travelgo.config.APIResponse;
import com.backend.travelgo.dto.request.LoginRequest;
import com.backend.travelgo.dto.request.RegisterRequest;
import com.backend.travelgo.dto.response.LoginResponse;
import com.backend.travelgo.security.service.LoginService;
import com.backend.travelgo.security.service.RegisterService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final LoginService loginService;
    private final RegisterService registerService;

    @PostMapping("/login")
    public ResponseEntity<APIResponse<LoginResponse>> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(loginService.login(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<APIResponse<Void>> logout() {
        return ResponseEntity.ok(loginService.logout());
    }

    @PostMapping("register")
    public APIResponse<?> register(@Valid @RequestBody RegisterRequest request) {
        return registerService.register(request);
    }
}
