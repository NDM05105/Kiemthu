package com.backend.travelgo.controller;

import com.backend.travelgo.config.APIResponse;
import com.backend.travelgo.dto.request.SearchTourRequest;
import com.backend.travelgo.dto.response.TourResponse;
import com.backend.travelgo.entity.Item;
import com.backend.travelgo.repository.ItemRepository;
import com.backend.travelgo.security.service.CloudinaryService;
import com.backend.travelgo.security.service.TourService;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/tours")
@RequiredArgsConstructor
public class TourController {
    private final TourService tourService;
    private final CloudinaryService cloudinaryService;
    private final ItemRepository itemRepository;

    // Tìm kiếm tour
    @PostMapping("/search")
    public APIResponse<List<TourResponse>> searchTours(@RequestBody SearchTourRequest request) {
        return tourService.searchTours(request);
    }

    // Tour đang hot
    @GetMapping("/hot")
    public APIResponse<List<TourResponse>> getHotTours() {
        return tourService.getToursHot();
    }

    // Danh sách tất cả tour
    @GetMapping
    public APIResponse<?> getAllTours(Pageable pageable) {
        return tourService.getAllTours(pageable);
    }

    // Tour khuyến mãi
    @GetMapping("/sales")
    public APIResponse<List<TourResponse>> getToursPromotion() {
        return tourService.getToursPromotion();
    }

    // ============================================================
    // THÊM MỚI: Upload nhiều ảnh cho 1 tour
    // Gọi: POST /api/tours/1/images (1 = ID tour)
    // Gửi kèm: files = danh sách file ảnh
    // ============================================================
    @PostMapping("/{tourId}/images")
    public APIResponse<?> uploadTourImages(
            @PathVariable Integer tourId, // ID của tour
            @RequestParam("files") List<MultipartFile> files // danh sách ảnh
    ) {
        try {
            // Tìm tour theo ID
            Item item = itemRepository.findById(tourId)
                    .orElseThrow(() -> new Exception("Không tìm thấy tour với ID: " + tourId));

            // Upload tất cả ảnh lên Cloudinary, nhận về danh sách link
            List<String> newUrls = cloudinaryService.uploadMultipleImages(files, "tours");

            // Lấy danh sách ảnh cũ (nếu có)
            List<String> currentImages = item.getImages();
            if (currentImages == null) {
                currentImages = new ArrayList<>();
            }

            // Thêm ảnh mới vào danh sách ảnh cũ
            currentImages.addAll(newUrls);
            item.setImages(currentImages);

            // Lưu vào database
            itemRepository.save(item);

            return APIResponse.success(currentImages); // trả về toàn bộ danh sách ảnh
        } catch (Exception e) {
            return APIResponse.error("Lỗi: " + e.getMessage());
        }
    }

    // ============================================================
    // THÊM MỚI: Xóa 1 ảnh của tour
    // Gọi: DELETE /api/tours/1/images?imageUrl=https://...
    // ============================================================
    @DeleteMapping("/{tourId}/images")
    public APIResponse<?> deleteTourImage(
            @PathVariable Integer tourId,
            @RequestParam("imageUrl") String imageUrl // link ảnh cần xóa
    ) {
        try {
            Item item = itemRepository.findById(tourId)
                    .orElseThrow(() -> new Exception("Không tìm thấy tour"));

            // Xóa ảnh trên Cloudinary
            cloudinaryService.deleteImage(imageUrl);

            // Xóa link ảnh khỏi danh sách trong database
            List<String> images = item.getImages();
            if (images != null) {
                images.remove(imageUrl);
                item.setImages(images);
                itemRepository.save(item);
            }

            return APIResponse.success("Đã xóa ảnh thành công");
        } catch (Exception e) {
            return APIResponse.error("Lỗi: " + e.getMessage());
        }
    }
}
