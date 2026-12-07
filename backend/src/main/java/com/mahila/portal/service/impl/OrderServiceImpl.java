package com.mahila.portal.service.impl;

import com.mahila.portal.dto.customer.AddressRequest;
import com.mahila.portal.dto.order.CheckoutRequest;
import com.mahila.portal.dto.order.OrderDto;
import com.mahila.portal.dto.order.UpdateOrderStatusRequest;
import com.mahila.portal.dto.order.VerifyPaymentRequest;
import com.mahila.portal.entity.*;
import com.mahila.portal.entity.enums.*;
import com.mahila.portal.exception.BadRequestException;
import com.mahila.portal.exception.ForbiddenException;
import com.mahila.portal.exception.ResourceNotFoundException;
import com.mahila.portal.mapper.PortalMapper;
import com.mahila.portal.repository.*;
import com.mahila.portal.service.NotificationService;
import com.mahila.portal.service.OrderService;
import com.mahila.portal.service.payment.PaymentGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final AddressRepository addressRepository;
    private final UserRepository userRepository;
    private final ShgGroupRepository shgGroupRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentGateway paymentGateway;
    private final NotificationService notificationService;
    private final PortalMapper mapper;
    private final BigDecimal freeThreshold;
    private final BigDecimal standardDelivery;

    public OrderServiceImpl(
            OrderRepository orderRepository,
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository,
            AddressRepository addressRepository,
            UserRepository userRepository,
            ShgGroupRepository shgGroupRepository,
            PaymentRepository paymentRepository,
            PaymentGateway paymentGateway,
            NotificationService notificationService,
            PortalMapper mapper,
            @Value("${app.order.free-delivery-threshold:500.00}") BigDecimal freeThreshold,
            @Value("${app.order.standard-delivery-charge:50.00}") BigDecimal standardDelivery) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
        this.shgGroupRepository = shgGroupRepository;
        this.paymentRepository = paymentRepository;
        this.paymentGateway = paymentGateway;
        this.notificationService = notificationService;
        this.mapper = mapper;
        this.freeThreshold = freeThreshold;
        this.standardDelivery = standardDelivery;
    }

    @Override
    @Transactional
    public OrderDto placeOrder(Long customerId, CheckoutRequest request) {
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer account not found."));

        Cart cart = cartRepository.findByUserId(customerId)
                .orElseThrow(() -> new BadRequestException("Your shopping cart is empty."));

        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Cannot place order with an empty cart.");
        }

        Address address = resolveAddress(customer, request);

        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setCustomer(customer);
        order.setAddress(address);
        order.setShippingRecipientName(address.getRecipientName());
        order.setShippingPhone(address.getPhone());
        order.setShippingFullAddress(address.formatFullAddress());
        order.setPaymentMethod(request.getPaymentMethod());
        order.setStatus(OrderStatus.PLACED);
        order.setNotes(request.getNotes());

        BigDecimal subtotal = BigDecimal.ZERO;
        Set<User> shgOwnersToNotify = new HashSet<>();

        for (CartItem cartItem : cart.getItems()) {
            Product product = productRepository.findByIdForUpdate(cartItem.getProduct().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found."));

            if (product.getApprovalStatus() != ProductApprovalStatus.APPROVED || !product.isActive()
                    || product.getShgGroup().getVerificationStatus() != ShgVerificationStatus.VERIFIED) {
                throw new BadRequestException("Product '" + product.getName() + "' is no longer available.");
            }
            if (cartItem.getQuantity() > product.getStockQuantity()) {
                throw new BadRequestException("Insufficient stock for '" + product.getName()
                        + "'. Available: " + product.getStockQuantity());
            }

            product.setStockQuantity(product.getStockQuantity() - cartItem.getQuantity());
            productRepository.save(product);

            BigDecimal unitPrice = product.getEffectivePrice();
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            subtotal = subtotal.add(lineTotal);

            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProduct(product);
            oi.setShgGroup(product.getShgGroup());
            oi.setProductName(product.getName());
            oi.setQuantity(cartItem.getQuantity());
            oi.setUnitPrice(unitPrice);
            oi.setLineTotal(lineTotal);
            oi.setItemStatus(OrderStatus.PLACED);
            order.getItems().add(oi);

            shgOwnersToNotify.add(product.getShgGroup().getUser());
        }

        BigDecimal deliveryCharge = subtotal.compareTo(freeThreshold) >= 0 ? BigDecimal.ZERO : standardDelivery;
        BigDecimal totalAmount = subtotal.add(deliveryCharge);

        order.setSubtotalAmount(subtotal);
        order.setDeliveryCharge(deliveryCharge);
        order.setTotalAmount(totalAmount);

        order = orderRepository.save(order);

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setAmount(totalAmount);

        if (request.getPaymentMethod() == PaymentMethod.COD) {
            payment.setProvider("COD");
            payment.setTransactionReference("COD-" + order.getOrderNumber());
            payment.setPaymentStatus(PaymentStatus.PENDING);
        } else {
            String gatewayOrderId = paymentGateway.createGatewayOrder(order);
            payment.setProvider(paymentGateway.getProviderName());
            payment.setGatewayOrderId(gatewayOrderId);
            payment.setPaymentStatus(PaymentStatus.PENDING);
        }

        paymentRepository.save(payment);
        order.setPayment(payment);

        cart.getItems().clear();
        cartItemRepository.deleteByCartId(cart.getId());

        final Order savedOrder = order;
        shgOwnersToNotify.forEach(owner -> notificationService.createNotification(
                owner,
                "New Order #" + savedOrder.getOrderNumber(),
                "You received a new order worth ₹" + savedOrder.getTotalAmount() + ".",
                "ORDER",
                savedOrder.getId()
        ));

        notificationService.createNotification(
                customer,
                "Order Placed #" + savedOrder.getOrderNumber(),
                "Your order has been placed successfully! Total: ₹" + savedOrder.getTotalAmount(),
                "ORDER",
                savedOrder.getId()
        );

        return mapper.toOrderDto(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDto> getCustomerOrders(Long customerId) {
        return orderRepository.findByCustomerIdOrderByPlacedAtDesc(customerId)
                .stream()
                .map(mapper::toOrderDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDto getOrderDetails(Long userId, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found."));
        validateOrderAccess(userId, order);
        return mapper.toOrderDto(order);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDto trackByOrderNumber(Long userId, String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderNumber));
        validateOrderAccess(userId, order);
        return mapper.toOrderDto(order);
    }

    @Override
    @Transactional
    public OrderDto cancelOrderByCustomer(Long customerId, Long orderId, String reason) {
        Order order = orderRepository.findByIdAndCustomerId(orderId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found."));

        if (!order.getStatus().isCancellableByCustomer()) {
            throw new BadRequestException("Order cannot be cancelled once it is in status: " + order.getStatus());
        }

        restoreInventoryAndCancel(order, reason != null && !reason.isBlank() ? reason : "Cancelled by customer");
        return mapper.toOrderDto(orderRepository.save(order));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDto> getShgOrders(Long shgUserId) {
        ShgGroup shg = shgGroupRepository.findByUserId(shgUserId)
                .orElseThrow(() -> new ResourceNotFoundException("SHG profile not found."));
        return orderRepository.findOrdersByShgGroupId(shg.getId())
                .stream()
                .map(mapper::toOrderDto)
                .toList();
    }

    @Override
    @Transactional
    public OrderDto updateOrderStatusByShg(Long shgUserId, Long orderId, UpdateOrderStatusRequest request) {
        ShgGroup shg = shgGroupRepository.findByUserId(shgUserId)
                .orElseThrow(() -> new ResourceNotFoundException("SHG profile not found."));

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found."));

        boolean ownsItem = order.getItems().stream()
                .anyMatch(item -> item.getShgGroup().getId().equals(shg.getId()));
        if (!ownsItem) {
            throw new ForbiddenException("This order does not contain products from your SHG.");
        }

        OrderStatus next = request.getStatus();
        if (!order.getStatus().canTransitionTo(next)) {
            throw new BadRequestException("Invalid status transition from " + order.getStatus() + " to " + next);
        }

        if (next == OrderStatus.CANCELLED) {
            restoreInventoryAndCancel(order,
                    request.getReason() != null && !request.getReason().isBlank()
                            ? request.getReason()
                            : "Rejected by SHG");
        } else {
            order.setStatus(next);
            order.getItems().forEach(item -> item.setItemStatus(next));
            if (next == OrderStatus.DELIVERED && order.getPayment() != null
                    && order.getPaymentMethod() == PaymentMethod.COD) {
                order.getPayment().setPaymentStatus(PaymentStatus.PAID);
                order.getPayment().setPaymentDate(LocalDateTime.now());
            }
        }

        order = orderRepository.save(order);
        notificationService.createNotification(
                order.getCustomer(),
                "Order #" + order.getOrderNumber() + " Updated",
                "Your order status is now: " + order.getStatus(),
                "ORDER",
                order.getId()
        );

        return mapper.toOrderDto(order);
    }

    @Override
    @Transactional
    public OrderDto verifyOnlinePayment(Long customerId, Long orderId, VerifyPaymentRequest request) {
        Order order = orderRepository.findByIdAndCustomerId(orderId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found."));

        Payment payment = order.getPayment();
        if (payment == null || payment.getPaymentMethod() != PaymentMethod.ONLINE) {
            throw new BadRequestException("Order is not an online payment order.");
        }

        boolean valid = paymentGateway.verifySignature(
                request.getGatewayOrderId(),
                request.getGatewayPaymentId(),
                request.getGatewaySignature());

        if (!valid) {
            payment.setPaymentStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);
            throw new BadRequestException("Payment signature verification failed.");
        }

        payment.setGatewayOrderId(request.getGatewayOrderId());
        payment.setTransactionReference(request.getGatewayPaymentId());
        payment.setGatewaySignature(request.getGatewaySignature());
        payment.setPaymentStatus(PaymentStatus.PAID);
        payment.setPaymentDate(LocalDateTime.now());
        paymentRepository.save(payment);

        if (order.getStatus() == OrderStatus.PLACED) {
            order.setStatus(OrderStatus.CONFIRMED);
            order.getItems().forEach(item -> item.setItemStatus(OrderStatus.CONFIRMED));
            orderRepository.save(order);
        }

        return mapper.toOrderDto(order);
    }

    private void restoreInventoryAndCancel(Order order, String reason) {
        for (OrderItem item : order.getItems()) {
            Product product = productRepository.findByIdForUpdate(item.getProduct().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found."));
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
            productRepository.save(product);
            item.setItemStatus(OrderStatus.CANCELLED);
        }
        order.setStatus(OrderStatus.CANCELLED);
        order.setCancellationReason(reason);
        if (order.getPayment() != null && order.getPayment().getPaymentStatus() == PaymentStatus.PAID) {
            order.getPayment().setPaymentStatus(PaymentStatus.REFUNDED);
        }
    }

    private Address resolveAddress(User customer, CheckoutRequest request) {
        if (request.getAddressId() != null) {
            return addressRepository.findByIdAndUserId(request.getAddressId(), customer.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Selected delivery address not found."));
        }
        if (request.getNewAddress() == null) {
            throw new BadRequestException("Please select a delivery address or provide a new address.");
        }
        AddressRequest nr = request.getNewAddress();
        Address addr = new Address();
        addr.setUser(customer);
        addr.setRecipientName(nr.getRecipientName().trim());
        addr.setPhone(nr.getPhone().trim());
        addr.setAddressLine1(nr.getAddressLine1().trim());
        addr.setAddressLine2(nr.getAddressLine2());
        addr.setVillageOrCity(nr.getVillageOrCity().trim());
        addr.setTaluka(nr.getTaluka());
        addr.setDistrict(nr.getDistrict().trim());
        addr.setState(nr.getState() != null && !nr.getState().isBlank() ? nr.getState().trim() : "Maharashtra");
        addr.setPincode(nr.getPincode().trim());
        addr.setLandmark(nr.getLandmark());
        addr.setDefaultAddress(nr.isDefaultAddress());
        return addressRepository.save(addr);
    }

    private void validateOrderAccess(Long userId, Order order) {
        if (order.getCustomer().getId().equals(userId)) {
            return;
        }
        User caller = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        if (caller.getRole().getName() == RoleName.ADMIN) {
            return;
        }
        if (caller.getRole().getName() == RoleName.SHG) {
            ShgGroup shg = shgGroupRepository.findByUserId(userId).orElse(null);
            if (shg != null && order.getItems().stream().anyMatch(i -> i.getShgGroup().getId().equals(shg.getId()))) {
                return;
            }
        }
        throw new ForbiddenException("You do not have permission to view this order.");
    }

    private String generateOrderNumber() {
        String suffix = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "MSSP-" + Year.now().getValue() + "-" + suffix;
    }
}
