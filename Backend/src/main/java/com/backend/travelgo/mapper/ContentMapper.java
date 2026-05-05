package com.backend.travelgo.mapper;

import com.backend.travelgo.dto.response.ContentResponse;
import com.backend.travelgo.entity.Content;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ContentMapper {
    public ContentResponse toResponse(Content content) {
        ContentResponse response = new ContentResponse();
        response.setId(content.getId());
        response.setTitle(content.getTitle());
        response.setContent(content.getContent());
        response.setImage(content.getImageURL());
        response.setPublishedAt(content.getPublishedAt() != null ? content.getPublishedAt().toLocalDate() : null);

        if (content.getEmployee() != null) {
            response.setEmployeeName(content.getEmployee().getFullName());
            response.setEmployeeAvatar(content.getEmployee().getAccount() != null ? content.getEmployee().getAccount().getImageURL() : null);
        }

        return response;
    }

    public List<ContentResponse> toResponseList(List<Content> contents) {
        return contents.stream().map(this::toResponse).collect(Collectors.toList());
    }
}
