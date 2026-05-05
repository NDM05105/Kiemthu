package com.backend.travelgo.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class UserInfoResponse {
    String fullName;
    String email;
    String phoneNumber;
}
