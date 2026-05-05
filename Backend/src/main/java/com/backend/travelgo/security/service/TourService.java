package com.backend.travelgo.security.service;

import com.backend.travelgo.config.APIResponse;
import com.backend.travelgo.dto.request.SearchTourRequest;
import com.backend.travelgo.dto.response.TourResponse;
import com.backend.travelgo.entity.Item;
import com.backend.travelgo.entity.Order;
import com.backend.travelgo.entity.enums.ItemStatus;
import com.backend.travelgo.entity.enums.OrderStatus;
import com.backend.travelgo.mapper.ItemMapper;
import com.backend.travelgo.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.apache.logging.log4j.ThreadContext.isEmpty;

@Service
@RequiredArgsConstructor
public class TourService {
    private final ItemRepository itemRepository;
    private final ItemMapper itemMapper;

    public APIResponse<List<TourResponse>> searchTours(SearchTourRequest request) {
        try {
            BigDecimal minPrice = null;
            BigDecimal maxPrice = null;

            if (request.getPrice() != null) {
                switch (request.getPrice()) {
                    case "under_1m":
                        maxPrice = new BigDecimal("1000000.00");
                        break;
                    case "1_5m":
                        minPrice = new BigDecimal("1000000.00");
                        maxPrice = new BigDecimal("5000000.00");
                        break;
                    case "above_5m":
                        minPrice = new BigDecimal("5000000.00");
                        break;
                }
            }
            LocalDate checkIn = request.getCheckIn();
            LocalDate checkOut = request.getCheckOut();

            List<Item> items = itemRepository.searchItems(
                    request.getDestination(),
                    checkIn,
                    checkOut,
                    minPrice,
                    maxPrice,
                    ItemStatus.VISIBLE);

            if (items == null || items.isEmpty()) {
                return APIResponse.notFound();
            }

            List<TourResponse> availableTours = itemMapper.toDtoList(items).stream()
                    .filter(tour -> tour.getAvailableTickets() != null && tour.getAvailableTickets() > 0)
                    .collect(Collectors.toList());

            if (availableTours.isEmpty()) {
                return APIResponse.<List<TourResponse>>builder()
                        .code(404)
                        .message("Tất cả tour bạn tìm đã hết vé")
                        .result(null)
                        .build();
            }

            return APIResponse.success(availableTours);

        } catch (Exception e) {
            // Log lỗi chi tiết
            e.printStackTrace();
            System.err.println("Lỗi khi tìm kiếm tour: " + e.getMessage());

            return APIResponse.<List<TourResponse>>builder()
                    .code(500)
                    .message("Lỗi khi tìm kiếm tour: " + e.getMessage())
                    .result(null)
                    .build();
        }
    }

    public APIResponse<List<TourResponse>> getToursHot() {
        List<Item> items = itemRepository.findTop20HotTours();

        if (items == null || items.isEmpty()) {
            return APIResponse.notFound();
        }

        List<TourResponse> result = items.stream().map(item -> {
            TourResponse dto = new TourResponse();
            try {
                dto.setId(item.getId());
                dto.setTitleTour(item.getTitleTour());
                dto.setDescription(item.getDescription());
                dto.setEmployee(item.getEmployee());
                dto.setDateTour(item.getDateTour());
                dto.setDateEndTour(item.getDateEndTour());
                dto.setLocated(item.getLocated());
                dto.setVehicle(item.getVehicle());
                dto.setPrice(item.getPrice());
                dto.setTotal(item.getTotal());
                dto.setComparatingPrice(item.getComparatingPrice());
                dto.setImages(item.getImages());

                // Tính số vé còn trống, kiểm tra null safe
                int bookedTickets = 0;
                if (item.getOrders() != null) {
                    bookedTickets = item.getOrders().stream()
                            .filter(order -> order != null)
                            .filter(order -> order.getDeletedAt() == null)
                            .filter(order -> order.getStatus() != null && order.getStatus() != OrderStatus.CANCELED)
                            .mapToInt(Order::getAmountTicket)
                            .sum();
                }
                dto.setAvailableTickets(item.getTotal() - bookedTickets);
            } catch (Exception e) {
                // Nếu lỗi map, vẫn log và set mặc định
                e.printStackTrace();
                dto.setAvailableTickets(0);
            }
            return dto;
        }).collect(Collectors.toList());

        // Lọc tour còn vé
        List<TourResponse> availableTours = result.stream()
                .filter(tour -> tour.getAvailableTickets() > 0)
                .collect(Collectors.toList());

        if (availableTours.isEmpty()) {
            return APIResponse.<List<TourResponse>>builder()
                    .code(404)
                    .message("Tất cả tour hot đã hết vé")
                    .result(null)
                    .build();
        }

        return APIResponse.success(availableTours);
    }

    // get all tours
    public APIResponse<?> getAllTours(Pageable pageable) {
        try {
            // Lấy tất cả tour còn hiển thị (status = VISIBLE) và chưa bị xóa
            Page<Item> itemPage = itemRepository.findByStatusAndDeletedAtIsNull(ItemStatus.VISIBLE, pageable);
            List<TourResponse> tours = itemMapper.toDtoList(itemPage.getContent()).stream()
                    .filter(tour -> tour.getAvailableTickets() != null && tour.getAvailableTickets() > 0)
                    .collect(Collectors.toList());

            if (tours.isEmpty()) {
                return APIResponse.<List<TourResponse>>builder()
                        .code(404)
                        .message("Không có tour còn vé trong trang này")
                        .result(null)
                        .build();
            }

            // Trả về dữ liệu kèm thông tin phân trang
            return APIResponse.success(Map.of(
                    "tours", tours,
                    "currentPage", itemPage.getNumber(),
                    "totalItems", itemPage.getTotalElements(),
                    "totalPages", itemPage.getTotalPages()));

        } catch (Exception e) {
            e.printStackTrace();
            return APIResponse.error("Lỗi khi lấy danh sách tour: " + e.getMessage());
        }
    }

    // chi tiết tour
    public APIResponse<TourResponse> getTourDetails(Integer id) {
        try {
            Optional<Item> optItem = itemRepository.findByIdAndStatusAndDeletedAtIsNull(id, ItemStatus.VISIBLE);

            if (optItem.isEmpty()) {
                return APIResponse.notFound();
            }
            Item item = optItem.get();
            TourResponse tourResponse = itemMapper.toDto(item);
            return APIResponse.success(tourResponse);
        } catch (Exception e) {
            e.printStackTrace();
            return APIResponse.error("Lỗi khi lấy chi tiết tour: " + e.getMessage());
        }
    }

    // lấy tour khuyến mãi
    public APIResponse<List<TourResponse>> getToursPromotion() {
        try {
            List<Item> items = itemRepository.findItemsOfCategoriesWithActivePromotion();

            if (items.isEmpty()) {
                return APIResponse.error("Không có tour khuyến mãi nào");
            }

            List<TourResponse> response = itemMapper.toDtoList(items);
            return APIResponse.success(response);
        } catch (Exception e) {
            e.printStackTrace();
            return APIResponse.error("Lỗi khi lấy danh sách tour khuyến mãi: " + e.getMessage());
        }
    }
}
