package com.backend.travelgo.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SettingResponse {
    private String companyName;
    private String companyTax;
    private String companyAddress;
    private String phone;
    private String companyEmail;
    private String urlLogo;
}
