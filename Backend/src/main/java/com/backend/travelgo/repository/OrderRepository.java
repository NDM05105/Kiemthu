package com.backend.travelgo.repository;

import com.backend.travelgo.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Integer> {

    @Query("SELECT COALESCE(SUM(o.amountTicket), 0) " +
            "FROM Order o WHERE o.item.id = :itemId AND o.status <> 3")
    public Integer findBookedTickets(@Param("itemId") Integer itemId);

    @Modifying
    @Query("""
        INSERT INTO Order (item.id, user.id, amountTicket, date, address, status)
        VALUES (:itemId, :userId, :amountTicket, CURRENT_TIMESTAMP, :address, 0)
        """)
    public void createOrder(@Param("itemId") Integer itemId,
                          @Param("userId") Integer userId,
                          @Param("amountTicket") Integer amountTicket,
                          @Param("address") String address);

    public List<Order> findAllByUserId(Integer userId);

    //lấy top order của người dùng gần nhất và không bị hủy
    Order findTopByUserIdAndDeletedAtIsNullOrderByDateDesc(Integer userId);

    public Page<Order> findAllByUserId(Integer userId, Pageable pageable);
}
