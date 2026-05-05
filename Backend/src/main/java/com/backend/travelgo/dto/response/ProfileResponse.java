package com.backend.travelgo.dto.response;

import com.backend.travelgo.entity.enums.Rank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProfileResponse {
    private String username;
    private String imageUrl;
    private String fullname;
    private LocalDate dateOfBirth;
    private String phoneNumber;
    private String rankDescription;
}
