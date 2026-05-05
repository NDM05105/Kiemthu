package com.backend.travelgo.dto.response;

import com.backend.travelgo.entity.Employee;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class ItemResponse {
    Integer id;
    Employee employee;
    String titleTour;
    String description;
    LocalDate dateTour;
    LocalDate dateEndTour;
    String located;
    String vehicle;
    BigDecimal comparatingPrice;
    Float discount;
    BigDecimal price;
    Integer total;
    Integer availableTickets;
    List<String> images;
    String employeeImageURL;
}
