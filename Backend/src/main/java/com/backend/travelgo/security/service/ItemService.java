package com.backend.travelgo.security.service;

import com.backend.travelgo.entity.Item;
import com.backend.travelgo.entity.enums.ItemStatus;
import com.backend.travelgo.repository.ItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ItemService {
    @Autowired
    ItemRepository repo;

    @Autowired
    OrderService orderService;

    public List<Item> getItemByCategoryId(Integer categoryId) {
        List<Item> items = repo.findAllByDeletedAtIsNullAndStatusNotAndCategoryId(ItemStatus.HIDDEN, categoryId);
        return items;
    }

    public Item getDetailItem(Integer id) throws Exception {
        Optional<Item> item = repo.findByIdAndStatusNotAndDeletedAtIsNull(id, ItemStatus.HIDDEN);
        if (item == null) {
            throw new Exception("Không tìm thấy tour");
        }
        return item.get();
    }

    public boolean existActiveItemsByCategoryId(Integer categoryId) {
        return repo.existsByDeletedAtIsNullAndStatusNotAndCategoryId(ItemStatus.HIDDEN, categoryId);
    }

    // lấy ra số vé còn lại của tour
    public Integer availableTicket(Integer itemId, Integer total) {
        Integer bookedTicket = orderService.getBookedTickets(itemId);
        Integer availableTicket = bookedTicket == null ? 0 : total - bookedTicket;
        return availableTicket;
    }

    public Item getItemById(Integer id) throws Exception {
        Item i = repo.findById(id).orElseThrow(() -> new Exception("Không tìm thấy tour"));
        return i;
    }
}
