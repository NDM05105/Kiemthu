package com.backend.travelgo.security.service;

import com.backend.travelgo.entity.Account;
import com.backend.travelgo.entity.Cart;
import com.backend.travelgo.entity.Item;
import com.backend.travelgo.entity.enums.AccountStatus;
import com.backend.travelgo.entity.enums.ItemStatus;
import com.backend.travelgo.repository.AccountRepository;
import com.backend.travelgo.repository.CartRepository;
import com.backend.travelgo.repository.ItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CartService {

        @Autowired
        CartRepository repo;

        @Autowired
        AccountRepository accountRepo;

        @Autowired
        ItemRepository itemRepo;

        public void addItemToCart(Integer accountId, Integer itemId) throws Exception {
                // nếu tour ko còn (không VISIBLE)
                Item item = itemRepo.findByIdAndStatusNotAndDeletedAtIsNull(itemId, ItemStatus.HIDDEN)
                                .orElseThrow(() -> new Exception("Không tìm thấy tour!"));

                // kiểm tra tài khoản có hoạt động hay không
                Account account = accountRepo.findByIdAndStatusAndDeletedAtIsNull(accountId, AccountStatus.ACTIVE)
                                .orElseThrow(() -> new Exception("Không tìm thấy tài khoản!"));

                // đưa tour vào cart
                Cart cart = repo.findByAccountId(accountId).orElseThrow(() -> new Exception("Không tìm thấy cart!"));
                cart.getItems().add(item);
                repo.save(cart);
        }

        // lấy các active item trong cart theo account id
        public List<Item> getItemsByCart(Integer accountId) throws Exception {
                Account account = accountRepo.findByIdAndStatusAndDeletedAtIsNull(accountId, AccountStatus.ACTIVE)
                                .orElseThrow(() -> new Exception("Không tìm thấy tài khoản!"));
                Cart cart = repo.findById(account.getCart().getId())
                                .orElseThrow(() -> new Exception("Không tìm thấy cart!"));
                List<Item> items = new ArrayList<>(cart.getItems());
                items = items.stream().filter(
                                i -> itemRepo.existsByIdAndDeletedAtIsNullAndStatusNot(i.getId(), ItemStatus.HIDDEN))
                                .toList();
                return items;
        }

        public void removeItemFromCart(Integer accountId, Integer itemId) throws Exception {
                Account account = accountRepo.findByIdAndStatusAndDeletedAtIsNull(accountId, AccountStatus.ACTIVE)
                                .orElseThrow(() -> new Exception("Không tìm thấy tài khoản!"));
                Item item = itemRepo.findByIdAndStatusNotAndDeletedAtIsNull(itemId, ItemStatus.HIDDEN)
                                .orElseThrow(() -> new Exception("Không tìm thấy tour!"));
                account.getCart().getItems().remove(item);
                accountRepo.save(account);
        }
}
