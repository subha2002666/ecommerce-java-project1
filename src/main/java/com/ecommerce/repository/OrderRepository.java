package com.ecommerce.repository;

import com.ecommerce.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Order> findByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtDesc(
            LocalDateTime start, LocalDateTime end);

    @Query("select coalesce(sum(o.totalAmount), 0) from Order o")
    double sumTotalAmount();

    @Query("select coalesce(sum(o.totalAmount), 0) from Order o where o.createdAt >= :start and o.createdAt < :end")
    double sumTotalAmountBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
