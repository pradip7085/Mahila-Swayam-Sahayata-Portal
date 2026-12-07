package com.mahila.portal.controller;

import com.mahila.portal.dto.ApiResponse;
import com.mahila.portal.dto.cart.AddToCartRequest;
import com.mahila.portal.dto.cart.CartDto;
import com.mahila.portal.dto.cart.UpdateCartItemRequest;
import com.mahila.portal.service.CartService;
import com.mahila.portal.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<CartDto>> getCart() {
        return ResponseEntity.ok(ApiResponse.ok(cartService.getCart(SecurityUtils.getCurrentUserId())));
    }

    @PostMapping("/items")
    public ResponseEntity<ApiResponse<CartDto>> addItem(@Valid @RequestBody AddToCartRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Item added to cart",
                cartService.addItem(SecurityUtils.getCurrentUserId(), request)));
    }

    @PutMapping("/items/{id}")
    public ResponseEntity<ApiResponse<CartDto>> updateItem(
            @PathVariable Long id, @Valid @RequestBody UpdateCartItemRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Cart updated",
                cartService.updateItemQuantity(SecurityUtils.getCurrentUserId(), id, request)));
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<ApiResponse<CartDto>> removeItem(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Item removed from cart",
                cartService.removeItem(SecurityUtils.getCurrentUserId(), id)));
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> clearCart() {
        cartService.clearCart(SecurityUtils.getCurrentUserId());
        return ResponseEntity.ok(ApiResponse.ok("Cart cleared", null));
    }
}
