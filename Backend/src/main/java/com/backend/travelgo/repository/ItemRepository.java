package com.backend.travelgo.repository;

import com.backend.travelgo.entity.Item;
import com.backend.travelgo.entity.enums.ItemStatus;
import com.backend.travelgo.entity.Item;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.backend.travelgo.entity.enums.ItemStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ItemRepository extends JpaRepository<Item, Integer> {
    // Tìm kiếm tour
    @Query("SELECT i FROM Item i " +
            "WHERE (:destination IS NULL OR LOWER(i.located) LIKE LOWER(CONCAT('%', :destination, '%'))) " +
            "AND (:checkIn IS NULL OR i.dateTour >= :checkIn) " +
            "AND (:checkOut IS NULL OR i.dateEndTour <= :checkOut) " +
            "AND i.price IS NOT NULL " +
            "AND (:minPrice IS NULL OR i.price >= :minPrice) " +
            "AND (:maxPrice IS NULL OR i.price <= :maxPrice) " +
            "AND i.status = :status " +
            "AND i.deletedAt IS NULL")
    List<Item> searchItems(
            @Param("destination") String destination,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("status") ItemStatus status
    );

    //top 20 tour đang hot
    @Query(value = """
        SELECT i.*
        FROM items i
        LEFT JOIN orders o ON i.item_id = o.item_id
        WHERE i.status = 1 AND i.deleted_at IS NULL
        GROUP BY i.item_id
        ORDER BY COUNT(o.order_id) DESC
        LIMIT 20
    """, nativeQuery = true)
    List<Item> findTop20HotTours();

    public List<Item> findAllByDeletedAtIsNullAndStatusNotAndCategoryId(ItemStatus status, Integer categoryId);

    public Optional<Item> findByIdAndStatusNotAndDeletedAtIsNull(Integer id, ItemStatus status);

    //get all active items
    Page<Item> findByStatusAndDeletedAtIsNull(ItemStatus status, Pageable pageable);

    //details of item
    Optional<Item> findByIdAndStatusAndDeletedAtIsNull(Integer id, ItemStatus status);

    //kiểm tra xem có tồn tại item nào active và deleted_at = null không, theo categoryId
    boolean existsByDeletedAtIsNullAndStatusNotAndCategoryId(ItemStatus status, Integer categoryId);

    boolean existsByIdAndDeletedAtIsNullAndStatusNot(Integer itemId, ItemStatus status);
    //lấy tour khuyến mãi
    @Query("""
        SELECT DISTINCT i
        FROM Item i
        JOIN i.category c
        JOIN c.promotions p
        WHERE p.deletedAt IS NULL
          AND c.deletedAt IS NULL
          AND i.deletedAt IS NULL
          AND i.status = 1
          AND p.startDate <= CURRENT_DATE
          AND p.endDate >= CURRENT_DATE
    """)
    List<Item> findItemsOfCategoriesWithActivePromotion();

}
