package com.mahila.portal.service.impl;

import com.mahila.portal.dto.cart.AddToCartRequest;
import com.mahila.portal.dto.cart.CartDto;
import com.mahila.portal.dto.cart.UpdateCartItemRequest;
import com.mahila.portal.entity.Cart;
import com.mahila.portal.entity.CartItem;
import com.mahila.portal.entity.Product;
import com.mahila.portal.entity.User;
import com.mahila.portal.entity.enums.ProductApprovalStatus;
import com.mahila.portal.entity.enums.ShgVerificationStatus;
import com.mahila.portal.exception.BadRequestException;
import com.mahila.portal.exception.ResourceNotFoundException;
import com.mahila.portal.mapper.PortalMapper;
import com.mahila.portal.repository.CartItemRepository;
import com.mahila.portal.repository.CartRepository;
import com.mahila.portal.repository.ProductRepository;
import com.mahila.portal.repository.UserRepository;
import com.mahila.portal.service.CartService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final PortalMapper mapper;
    private final BigDecimal freeThreshold;
    private final BigDecimal standardDelivery;

    public CartServiceImpl(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            PortalMapper mapper,
            @Value("${app.order.free-delivery-threshold:500.00}") BigDecimal freeThreshold,
            @Value("${app.order.standard-delivery-charge:50.00}") BigDecimal standardDelivery) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.mapper = mapper;
        this.freeThreshold = freeThreshold;
        this.standardDelivery = standardDelivery;
    }

    @Override
    @Transactional
    public CartDto getCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        return mapper.toCartDto(cart, freeThreshold, standardDelivery);
    }

    @Override
    @Transactional
    public CartDto addItem(Long userId, AddToCartRequest request) {
        Cart cart = getOrCreateCart(userId);
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));

        if (product.getApprovalStatus() != ProductApprovalStatus.APPROVED || !product.isActive()
                || product.getShgGroup().getVerificationStatus() != ShgVerificationStatus.VERIFIED) {
            throw new BadRequestException("This product is currently unavailable for purchase.");
        }

        CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId())
                .orElse(null);

        int desiredQuantity = request.getQuantity() + (item != null ? item.getQuantity() : 0);
        if (desiredQuantity > product.getStockQuantity()) {
            throw new BadRequestException("Insufficient stock. Available quantity: " + product.getStockQuantity());
        }

        if (item == null) {
            item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setQuantity(request.getQuantity());
            cart.getItems().add(item);
        } else {
            item.setQuantity(desiredQuantity);
        }

        cartItemRepository.save(item);
        Cart refreshed = cartRepository.findById(cart.getId()).orElse(cart);
        return mapper.toCartDto(refreshed, freeThreshold, standardDelivery);
    }

    @Override
    @Transactional
    public CartDto updateItemQuantity(Long userId, Long cartItemId, UpdateCartItemRequest request) {
        CartItem item = cartItemRepository.findByIdAndCartUserId(cartItemId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found."));

        if (request.getQuantity() > item.getProduct().getStockQuantity()) {
            throw new BadRequestException("Insufficient stock. Available quantity: " + item.getProduct().getStockQuantity());
        }

        item.setQuantity(request.getQuantity());
        cartItemRepository.save(item);
        return getCart(userId);
    }

    @Override
    @Transactional
    public CartDto removeItem(Long userId, Long cartItemId) {
        CartItem item = cartItemRepository.findByIdAndCartUserId(cartItemId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found."));
        Cart cart = item.getCart();
        cart.getItems().remove(item);
        cartItemRepository.delete(item);
        return mapper.toCartDto(cart, freeThreshold, standardDelivery);
    }

    @Override
    @Transactional
    public void clearCart(Long userId) {
        cartRepository.findByUserId(userId).ifPresent(cart -> {
            cart.getItems().clear();
            cartItemRepository.deleteByCartId(cart.getId());
        });
    }

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId).orElseGet(() -> {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found."));
            Cart cart = new Cart();
            cart.setUser(user);
            return cartRepository.save(cart);
        });
    }
}
