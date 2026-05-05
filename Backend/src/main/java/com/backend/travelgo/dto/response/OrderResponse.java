package com.backend.travelgo.dto.response;

import com.backend.travelgo.entity.enums.OrderStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class OrderResponse {
    String tourTitle;
    BigDecimal tourPrice;
    LocalDateTime date;
    Integer ticketAmount;
    LocalDate dateTour;
    OrderStatus status;
}
