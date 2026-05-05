package com.backend.travelgo.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SearchTourRequest {
    private String destination;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private String price;
}
