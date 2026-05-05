package com.backend.travelgo.repository;

import com.backend.travelgo.entity.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

import java.util.List;
import java.util.Optional;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Integer> {
    public List<Promotion> findAllByUsersId(Integer userId);

    public Optional<Promotion> findByCodeAndDeletedAtIsNull(String code);
    List<Promotion> findByUsers_IdAndDeletedAtIsNullAndEndDateAfter(Integer userId, LocalDate date);
    @Query("SELECT p FROM Promotion p JOIN p.users u WHERE u.id = :userId AND p.deletedAt IS NULL AND (p.endDate IS NULL OR p.endDate >= :today)")
    List<Promotion> findValidVouchers(@Param("userId") Integer userId,
                                      @Param("today") LocalDate today);
//    Promotion findByCodeAndDeletedAtIsNull(String code);

}
