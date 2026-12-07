package com.mahila.portal.controller;

import com.mahila.portal.dto.ApiResponse;
import com.mahila.portal.dto.order.CheckoutRequest;
import com.mahila.portal.dto.order.OrderDto;
import com.mahila.portal.dto.order.VerifyPaymentRequest;
import com.mahila.portal.service.OrderService;
import com.mahila.portal.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<OrderDto>> placeOrder(@Valid @RequestBody CheckoutRequest request) {
        OrderDto order = orderService.placeOrder(SecurityUtils.getCurrentUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Order placed successfully", order));
    }

    @GetMapping("/my-orders")
    public ResponseEntity<ApiResponse<List<OrderDto>>> getMyOrders() {
        return ResponseEntity.ok(ApiResponse.ok(orderService.getCustomerOrders(SecurityUtils.getCurrentUserId())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderDto>> getOrderDetails(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(orderService.getOrderDetails(SecurityUtils.getCurrentUserId(), id)));
    }

    @GetMapping("/track/{orderNumber}")
    public ResponseEntity<ApiResponse<OrderDto>> trackByNumber(@PathVariable String orderNumber) {
        return ResponseEntity.ok(ApiResponse.ok(
                orderService.trackByOrderNumber(SecurityUtils.getCurrentUserId(), orderNumber)));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<OrderDto>> cancelOrder(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null ? body.get("reason") : null;
        return ResponseEntity.ok(ApiResponse.ok("Order cancelled",
                orderService.cancelOrderByCustomer(SecurityUtils.getCurrentUserId(), id, reason)));
    }

    @PostMapping("/{id}/verify-payment")
    public ResponseEntity<ApiResponse<OrderDto>> verifyPayment(
            @PathVariable Long id,
            @Valid @RequestBody VerifyPaymentRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Payment verified",
                orderService.verifyOnlinePayment(SecurityUtils.getCurrentUserId(), id, request)));
    }
}
