package com.backend.travelgo.mapper;

import com.backend.travelgo.dto.response.OrderResponse;

import com.backend.travelgo.entity.Item;
import com.backend.travelgo.entity.Order;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {
    public OrderResponse toOrderResponse(Order order) {
        Item item = order.getItem();
        return new OrderResponse(item.getTitleTour(), item.getPrice(), order.getDate(), order.getAmountTicket(), item.getDateTour(), order.getStatus());
    }
}
