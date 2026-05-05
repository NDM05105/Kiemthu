package com.backend.travelgo.dto.response;

import com.backend.travelgo.entity.enums.AccountRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoginResponse {
    private Integer accountId;
    private String fullName;
    private String message;
    private String token;
}
