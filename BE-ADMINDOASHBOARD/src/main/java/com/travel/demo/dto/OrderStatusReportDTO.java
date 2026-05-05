package com.travel.demo.dto;

import com.travel.demo.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderStatusReportDTO {
    private OrderStatus orderStatus;
    private Integer quantity;
}
