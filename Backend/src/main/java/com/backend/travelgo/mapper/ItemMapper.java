package com.backend.travelgo.mapper;

import com.backend.travelgo.dto.response.FavoriteTourResponse;
import com.backend.travelgo.dto.response.TourResponse;
import com.backend.travelgo.dto.response.ItemResponse;
import com.backend.travelgo.entity.Employee;
import com.backend.travelgo.entity.Item;
import com.backend.travelgo.entity.Order;
import com.backend.travelgo.entity.enums.OrderStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ItemMapper {

    // Chuyển một Item thành TourResponse
    public TourResponse toDto(Item item) {
        if (item == null) return null;

        // Tính số vé đã đặt (chỉ tính những order còn hiệu lực)
        int bookedTickets = 0;
        if (item.getOrders() != null) {
            bookedTickets = item.getOrders().stream()
                    .filter(order -> order.getStatus() != OrderStatus.CANCELED)
                    .filter(order -> order.getDeletedAt() == null)
                    .mapToInt(Order::getAmountTicket)
                    .sum();
        }
        int availableTickets = item.getTotal() - bookedTickets;

        return TourResponse.builder()
                .id(item.getId())
                .titleTour(item.getTitleTour())
                .description(item.getDescription())
                .employee(item.getEmployee())
                .dateTour(item.getDateTour())
                .dateEndTour(item.getDateEndTour())
                .located(item.getLocated())
                .vehicle(item.getVehicle())
                .total(item.getTotal())
                .availableTickets(availableTickets)
                .price(item.getPrice())
                .comparatingPrice(item.getComparatingPrice())
                .images(item.getImages())
                .build();
    }
    // Chuyển danh sách Item thành danh sách TourResponse
    public List<TourResponse> toDtoList(List<Item> items) {
        if (items == null) return null;

        return items.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public ItemResponse toItemResponse(Item item) {
        if (item == null) {
            return null;
        }

        ItemResponse response = new ItemResponse();
        response.setId(item.getId());
        response.setEmployee(item.getEmployee());
        response.setTitleTour(item.getTitleTour());
        response.setDescription(item.getDescription());
        response.setDateTour(item.getDateTour());
        response.setDateEndTour(item.getDateEndTour());
        response.setLocated(item.getLocated());
        response.setVehicle(item.getVehicle());
        response.setComparatingPrice(item.getComparatingPrice());
        response.setDiscount(item.getDiscount());
        response.setPrice(item.getPrice());
        response.setTotal(item.getTotal());
        response.setImages(item.getImages());

        return response;
    }

    public ItemResponse toItemResponse(Item item, Integer availableTickets, String employeeImageURL) {
        if (item == null) {
            return null;
        }
        ItemResponse response = new ItemResponse();
        response.setId(item.getId());
        response.setEmployee(item.getEmployee());
        response.setTitleTour(item.getTitleTour());
        response.setDescription(item.getDescription());
        response.setDateTour(item.getDateTour());
        response.setDateEndTour(item.getDateEndTour());
        response.setLocated(item.getLocated());
        response.setVehicle(item.getVehicle());
        response.setComparatingPrice(item.getComparatingPrice());
        response.setDiscount(item.getDiscount());
        response.setPrice(item.getPrice());
        response.setTotal(item.getTotal());
        response.setAvailableTickets(availableTickets);
        response.setImages(item.getImages());
        response.setEmployeeImageURL(employeeImageURL);
        return response;
    }
    public FavoriteTourResponse itemInCartResponse(Item item) {
        return new FavoriteTourResponse(item.getId(), item.getTitleTour(), item.getDateTour(), item.getPrice(),
                item.getImages() != null ? item.getImages().get(0) : null);
    }
}
