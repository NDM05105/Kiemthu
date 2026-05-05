package com.backend.travelgo.controller;

import com.cloudinary.Cloudinary;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class TestCloudController {
    private final Cloudinary cloudinary;
    @GetMapping("/test-cloud")
    public String testCloud() {
        return "✅ Cloudinary connected: "+ cloudinary.config.cloudName;
    }
}
