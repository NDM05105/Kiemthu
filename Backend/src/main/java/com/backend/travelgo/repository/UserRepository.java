package com.backend.travelgo.repository;

import com.backend.travelgo.entity.Account;
import com.backend.travelgo.entity.Promotion;
import com.backend.travelgo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByAccount(Account account);
    boolean existsByUsername(String username);
    Optional<User> findByAccountId(Integer accountId);
}
