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
public class VoucherResponse {
    private Double percentDecrease;
    private String code;
    private LocalDate startDate;
    private LocalDate endDate;
    private String title;
    private String description;
}
