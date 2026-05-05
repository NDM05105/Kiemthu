package com.backend.travelgo.repository;

import com.backend.travelgo.entity.Account;
import com.backend.travelgo.entity.enums.AccountRole;
import com.backend.travelgo.entity.enums.AccountStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Integer> {
    Optional<Account> findById(Integer id);
    Optional<Account> findByEmailAndRoleAndDeletedAtIsNull(String email, AccountRole role);
    boolean existsByEmailAndRoleAndDeletedAtIsNull(String email, AccountRole role);
    //tìm = id và status (=0) và deleted at = null
    Optional<Account> findByIdAndStatusAndDeletedAtIsNull(Integer accountId, AccountStatus status);
    Optional<Account> findByEmailAndDeletedAtIsNull(String email);
}