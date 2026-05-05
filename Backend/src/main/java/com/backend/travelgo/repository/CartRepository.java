package com.backend.travelgo.repository;

import com.backend.travelgo.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Integer> {
    //Tìm cart theo account id
    public Optional<Cart> findByAccountId(Integer accountId);

}
