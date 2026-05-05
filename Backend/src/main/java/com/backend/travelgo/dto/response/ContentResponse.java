package com.backend.travelgo.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ContentResponse {
    private Integer id;
    private String title;
    private String content;
    private String image;
    private String employeeName;
    private String employeeAvatar;
    private LocalDate publishedAt;
}
