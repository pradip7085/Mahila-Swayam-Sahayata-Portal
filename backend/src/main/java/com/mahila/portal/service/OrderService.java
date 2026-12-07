package com.mahila.portal.service;

import com.mahila.portal.dto.order.CheckoutRequest;
import com.mahila.portal.dto.order.OrderDto;
import com.mahila.portal.dto.order.UpdateOrderStatusRequest;
import com.mahila.portal.dto.order.VerifyPaymentRequest;

import java.util.List;

public interface OrderService {
    OrderDto placeOrder(Long customerId, CheckoutRequest request);
    List<OrderDto> getCustomerOrders(Long customerId);
    OrderDto getOrderDetails(Long userId, Long orderId);
    OrderDto trackByOrderNumber(Long userId, String orderNumber);
    OrderDto cancelOrderByCustomer(Long customerId, Long orderId, String reason);
    List<OrderDto> getShgOrders(Long shgUserId);
    OrderDto updateOrderStatusByShg(Long shgUserId, Long orderId, UpdateOrderStatusRequest request);
    OrderDto verifyOnlinePayment(Long customerId, Long orderId, VerifyPaymentRequest request);
}
