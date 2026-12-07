package com.mahila.portal.repository;

import com.mahila.portal.entity.Order;
import com.mahila.portal.entity.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByCustomerIdOrderByPlacedAtDesc(Long customerId);

    Optional<Order> findByIdAndCustomerId(Long id, Long customerId);

    Optional<Order> findByOrderNumber(String orderNumber);

    List<Order> findAllByOrderByPlacedAtDesc();

    @Query("SELECT DISTINCT o FROM Order o JOIN o.items i WHERE i.shgGroup.id = :shgGroupId ORDER BY o.placedAt DESC")
    List<Order> findOrdersByShgGroupId(@Param("shgGroupId") Long shgGroupId);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.status <> :excludedStatus")
    BigDecimal sumTotalRevenueExcludingStatus(@Param("excludedStatus") OrderStatus excludedStatus);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.status <> :excludedStatus AND o.placedAt >= :since")
    BigDecimal sumRevenueSinceExcludingStatus(@Param("excludedStatus") OrderStatus excludedStatus,
                                              @Param("since") LocalDateTime since);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = :status")
    long countByStatus(@Param("status") OrderStatus status);
}
