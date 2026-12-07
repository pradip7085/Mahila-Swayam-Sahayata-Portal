package com.mahila.portal.service;

import com.mahila.portal.dto.cart.AddToCartRequest;
import com.mahila.portal.dto.cart.CartDto;
import com.mahila.portal.dto.cart.UpdateCartItemRequest;

public interface CartService {
    CartDto getCart(Long userId);
    CartDto addItem(Long userId, AddToCartRequest request);
    CartDto updateItemQuantity(Long userId, Long cartItemId, UpdateCartItemRequest request);
    CartDto removeItem(Long userId, Long cartItemId);
    void clearCart(Long userId);
}
