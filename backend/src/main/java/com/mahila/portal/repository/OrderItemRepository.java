package com.mahila.portal.repository;

import com.mahila.portal.entity.OrderItem;
import com.mahila.portal.entity.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByOrderIdAndShgGroupId(Long orderId, Long shgGroupId);

    @Query("SELECT COALESCE(SUM(oi.lineTotal), 0) FROM OrderItem oi WHERE oi.shgGroup.id = :shgGroupId AND oi.order.status <> :excluded")
    BigDecimal sumShgRevenueExcludingStatus(@Param("shgGroupId") Long shgGroupId, @Param("excluded") OrderStatus excluded);

    @Query("SELECT COALESCE(SUM(oi.lineTotal), 0) FROM OrderItem oi WHERE oi.shgGroup.id = :shgGroupId AND oi.order.status <> :excluded AND oi.order.placedAt >= :since")
    BigDecimal sumShgRevenueSince(@Param("shgGroupId") Long shgGroupId,
                                  @Param("excluded") OrderStatus excluded,
                                  @Param("since") LocalDateTime since);

    @Query("SELECT oi.product.id, oi.productName, SUM(oi.quantity), SUM(oi.lineTotal) " +
           "FROM OrderItem oi WHERE oi.shgGroup.id = :shgGroupId AND oi.order.status <> :excluded " +
           "GROUP BY oi.product.id, oi.productName ORDER BY SUM(oi.quantity) DESC")
    List<Object[]> findTopSellingProductsByShg(@Param("shgGroupId") Long shgGroupId, @Param("excluded") OrderStatus excluded);

    @Query("SELECT CASE WHEN COUNT(oi) > 0 THEN true ELSE false END FROM OrderItem oi " +
           "WHERE oi.order.customer.id = :customerId AND oi.product.id = :productId AND oi.order.status = 'DELIVERED'")
    boolean hasCustomerPurchasedProduct(@Param("customerId") Long customerId, @Param("productId") Long productId);
}
