package com.backend.travelgo.security.service;

import com.backend.travelgo.config.APIResponse;
import com.backend.travelgo.dto.response.ContentResponse;
import com.backend.travelgo.entity.Content;
import com.backend.travelgo.entity.enums.ContentStatus;
import com.backend.travelgo.mapper.ContentMapper;
import com.backend.travelgo.repository.ContentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ContentService {
    private final ContentRepository contentRepository;
    private final ContentMapper mapper;

    // Lấy 4 tin mới nhất
    public List<ContentResponse> getLatestContents() {
        var contents = contentRepository.findTop3ByStatusAndDeletedAtIsNull(
                ContentStatus.PUBLISHED, PageRequest.of(0, 3));
        return mapper.toResponseList(contents);
    }

    // Lấy tất cả tin đã xuất bản
    public List<ContentResponse> getAllContents() {
        var contents = contentRepository.findAllPublished(ContentStatus.PUBLISHED);
        return mapper.toResponseList(contents);
    }

    // Chi tiết bài viết
    public APIResponse<?> getContentDetail(Integer id) {
        Optional<Content> optionalContent = contentRepository.findByIdAndStatusAndDeletedAtIsNull(id,
                ContentStatus.PUBLISHED);
        if (optionalContent.isEmpty()) {
            return APIResponse.error("Content chưa được xuất bản hoặc không tồn tại!");
        }
        Content content = optionalContent.get();
        ContentResponse response = mapper.toResponse(content);
        return APIResponse.success(response);
    }
}
