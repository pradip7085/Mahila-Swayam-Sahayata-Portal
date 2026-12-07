package com.mahila.portal.service;

import com.mahila.portal.dto.order.CheckoutRequest;
import com.mahila.portal.dto.order.OrderDto;
import com.mahila.portal.dto.order.UpdateOrderStatusRequest;
import com.mahila.portal.entity.*;
import com.mahila.portal.entity.enums.*;
import com.mahila.portal.exception.BadRequestException;
import com.mahila.portal.mapper.PortalMapper;
import com.mahila.portal.repository.*;
import com.mahila.portal.service.impl.OrderServiceImpl;
import com.mahila.portal.service.payment.RazorpayPaymentGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private CartRepository cartRepository;
    @Mock private CartItemRepository cartItemRepository;
    @Mock private ProductRepository productRepository;
    @Mock private AddressRepository addressRepository;
    @Mock private UserRepository userRepository;
    @Mock private ShgGroupRepository shgGroupRepository;
    @Mock private PaymentRepository paymentRepository;
    @Mock private NotificationService notificationService;

    private RazorpayPaymentGateway paymentGateway;
    private OrderServiceImpl orderService;

    private User customer;
    private User shgOwner;
    private ShgGroup shgGroup;
    private Product product;
    private Address address;
    private Cart cart;

    @BeforeEach
    void setUp() {
        paymentGateway = new RazorpayPaymentGateway("rzp_test_key", "rzp_test_secret_123456");
        orderService = new OrderServiceImpl(
                orderRepository, cartRepository, cartItemRepository, productRepository,
                addressRepository, userRepository, shgGroupRepository, paymentRepository,
                paymentGateway, notificationService, new PortalMapper(),
                new BigDecimal("500.00"), new BigDecimal("50.00"));

        Role custRole = new Role(RoleName.CUSTOMER, "Customer");
        Role shgRole = new Role(RoleName.SHG, "SHG");

        customer = new User();
        customer.setId(1L);
        customer.setFullName("Priya");
        customer.setEmail("priya@test.in");
        customer.setRole(custRole);

        shgOwner = new User();
        shgOwner.setId(2L);
        shgOwner.setFullName("Sunita");
        shgOwner.setRole(shgRole);

        shgGroup = new ShgGroup();
        shgGroup.setId(10L);
        shgGroup.setUser(shgOwner);
        shgGroup.setGroupName("Savitribai SHG");
        shgGroup.setVerificationStatus(ShgVerificationStatus.VERIFIED);

        Category category = new Category();
        category.setId(1L);
        category.setNameEn("Handicrafts");
        category.setNameMr("हस्तकला");

        product = new Product();
        product.setId(100L);
        product.setShgGroup(shgGroup);
        product.setCategory(category);
        product.setName("Bamboo Basket");
        product.setPrice(new BigDecimal("300.00"));
        product.setDiscountPrice(new BigDecimal("200.00"));
        product.setStockQuantity(10);
        product.setApprovalStatus(ProductApprovalStatus.APPROVED);
        product.setActive(true);

        address = new Address();
        address.setId(50L);
        address.setUser(customer);
        address.setRecipientName("Priya");
        address.setPhone("9876543210");
        address.setAddressLine1("MG Road");
        address.setVillageOrCity("Pune");
        address.setDistrict("Pune");
        address.setState("Maharashtra");
        address.setPincode("411001");

        cart = new Cart();
        cart.setId(5L);
        cart.setUser(customer);
        CartItem item = new CartItem();
        item.setId(1L);
        item.setCart(cart);
        item.setProduct(product);
        item.setQuantity(2);
        cart.getItems().add(item);
    }

    @Test
    void placeOrder_calculatesTotalsAndReducesStock() {
        CheckoutRequest req = new CheckoutRequest();
        req.setAddressId(50L);
        req.setPaymentMethod(PaymentMethod.COD);

        when(userRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(addressRepository.findByIdAndUserId(50L, 1L)).thenReturn(Optional.of(address));
        when(productRepository.findByIdForUpdate(100L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setId(99L);
            return o;
        });

        OrderDto result = orderService.placeOrder(1L, req);

        // 2 * 200 (effective discount price) = 400.00 (< 500 threshold -> +50 delivery = 450.00)
        assertEquals(new BigDecimal("400.00"), result.getSubtotalAmount());
        assertEquals(new BigDecimal("50.00"), result.getDeliveryCharge());
        assertEquals(new BigDecimal("450.00"), result.getTotalAmount());
        assertEquals(8, product.getStockQuantity());
        assertEquals(OrderStatus.PLACED, result.getStatus());
        verify(cartItemRepository).deleteByCartId(5L);
    }

    @Test
    void placeOrder_insufficientStock_throwsBadRequest() {
        product.setStockQuantity(1);
        CheckoutRequest req = new CheckoutRequest();
        req.setAddressId(50L);
        req.setPaymentMethod(PaymentMethod.COD);

        when(userRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(addressRepository.findByIdAndUserId(50L, 1L)).thenReturn(Optional.of(address));
        when(productRepository.findByIdForUpdate(100L)).thenReturn(Optional.of(product));

        assertThrows(BadRequestException.class, () -> orderService.placeOrder(1L, req));
    }

    @Test
    void cancelOrder_restoresStockAndMarksCancelled() {
        Order order = new Order();
        order.setId(99L);
        order.setCustomer(customer);
        order.setStatus(OrderStatus.PLACED);
        OrderItem oi = new OrderItem();
        oi.setProduct(product);
        oi.setShgGroup(shgGroup);
        oi.setQuantity(3);
        order.getItems().add(oi);

        when(orderRepository.findByIdAndCustomerId(99L, 1L)).thenReturn(Optional.of(order));
        when(productRepository.findByIdForUpdate(100L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderDto cancelled = orderService.cancelOrderByCustomer(1L, 99L, "Changed mind");

        assertEquals(OrderStatus.CANCELLED, cancelled.getStatus());
        assertEquals(13, product.getStockQuantity());
    }

    @Test
    void updateOrderStatus_invalidTransition_throwsBadRequest() {
        Order order = new Order();
        order.setId(99L);
        order.setCustomer(customer);
        order.setStatus(OrderStatus.DELIVERED);
        OrderItem oi = new OrderItem();
        oi.setProduct(product);
        oi.setShgGroup(shgGroup);
        order.getItems().add(oi);

        when(shgGroupRepository.findByUserId(2L)).thenReturn(Optional.of(shgGroup));
        when(orderRepository.findById(99L)).thenReturn(Optional.of(order));

        UpdateOrderStatusRequest req = new UpdateOrderStatusRequest();
        req.setStatus(OrderStatus.PLACED);

        assertThrows(BadRequestException.class, () -> orderService.updateOrderStatusByShg(2L, 99L, req));
    }

    @Test
    void razorpaySignatureVerification_rejectsTamperedSignature() {
        assertFalse(paymentGateway.verifySignature("order_123", "pay_456", "tampered_sig"));
    }
}
