package com.backend.travelgo.dto.response;

import com.backend.travelgo.entity.Employee;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TourResponse {
    private Integer id;
    private String titleTour;
    private String description;
    private Employee employee;
    private LocalDate dateTour;
    private LocalDate dateEndTour;
    private String located;
    private String vehicle;
    private BigDecimal comparatingPrice;
    private Float discount;
    private BigDecimal price;
    private Integer total;
    private Integer availableTickets;
    private List<String> images;
}
