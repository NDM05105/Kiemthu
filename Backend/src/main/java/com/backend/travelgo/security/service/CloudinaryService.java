package com.backend.travelgo.security.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CloudinaryService {
    private final Cloudinary cloudinary;

    // ====================================================
    // Upload 1 ảnh (dùng cho avatar, ảnh danh mục, logo...)
    // folder = tên thư mục lưu trên Cloudinary
    // ====================================================
    public String uploadImage(MultipartFile file, String folder) {
        try {
            Map uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", "travelgo/" + folder,
                            "resource_type", "auto"));
            return uploadResult.get("secure_url").toString(); // trả về link ảnh
        } catch (IOException e) {
            throw new RuntimeException("Không thể tải ảnh lên: " + e.getMessage());
        }
    }

    // Giữ lại method cũ để không bị lỗi chỗ khác
    public String uploadImage(MultipartFile file) {
        return uploadImage(file, "avatars");
    }

    // ====================================================
    // Upload NHIỀU ảnh (dùng cho tour - có thể chọn nhiều ảnh)
    // ====================================================
    public List<String> uploadMultipleImages(List<MultipartFile> files, String folder) {
        List<String> urls = new ArrayList<>();
        for (MultipartFile file : files) {
            String url = uploadImage(file, folder); // gọi lại method trên
            urls.add(url);
        }
        return urls; // trả về danh sách link ảnh
    }

    // ====================================================
    // Xóa ảnh khỏi Cloudinary (khi người dùng đổi/xóa ảnh)
    // ====================================================
    public void deleteImage(String imageUrl) {
        try {
            // Lấy "tên file" từ link Cloudinary để xóa
            String publicId = extractPublicId(imageUrl);
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        } catch (IOException e) {
            // Nếu xóa lỗi thì bỏ qua, không làm sập ứng dụng
            System.err.println("Không xóa được ảnh cũ: " + e.getMessage());
        }
    }

    // Hàm phụ: tách tên file từ link Cloudinary
    // Ví dụ link:
    // https://res.cloudinary.com/ml_default/image/upload/v123/travelgo/tours/abc.jpg
    // Tên file (public_id) = travelgo/tours/abc
    private String extractPublicId(String imageUrl) {
        String[] parts = imageUrl.split("/upload/");
        String afterUpload = parts[1]; // v123/travelgo/tours/abc.jpg
        String withoutVersion = afterUpload.replaceFirst("v\\d+/", ""); // travelgo/tours/abc.jpg
        int dotIndex = withoutVersion.lastIndexOf('.');
        return withoutVersion.substring(0, dotIndex); // travelgo/tours/abc
    }
}
