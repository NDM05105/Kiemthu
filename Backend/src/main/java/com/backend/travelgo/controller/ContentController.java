package com.backend.travelgo.controller;

import com.backend.travelgo.config.APIResponse;
import com.backend.travelgo.dto.response.ContentResponse;
import com.backend.travelgo.security.service.ContentService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/contents")
@RequiredArgsConstructor
public class ContentController {
    private final ContentService contentService;

    // Lấy 3 tin mới nhất
    @GetMapping("/newest")
    public List<ContentResponse> getLatestContents() {
        return contentService.getLatestContents();
    }

    // Lấy tất cả tin tức đã xuất bản
    @GetMapping
    public List<ContentResponse> getAllContents() {
        return contentService.getAllContents();
    }

    // Xem chi tiết tin tức
    @GetMapping("/{id}")
    public APIResponse<?> getContentDetail(@PathVariable Integer id) {
        return contentService.getContentDetail(id);
    }
}
