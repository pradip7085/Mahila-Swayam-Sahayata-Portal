package com.mahila.portal.controller;

import com.mahila.portal.dto.ApiResponse;
import com.mahila.portal.dto.product.CategoryDto;
import com.mahila.portal.dto.product.ProductDto;
import com.mahila.portal.dto.product.ReviewDto;
import com.mahila.portal.dto.product.ReviewRequest;
import com.mahila.portal.service.ProductService;
import com.mahila.portal.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/api/products")
    public ResponseEntity<ApiResponse<Page<ProductDto>>> browseProducts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long shgId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "newest") String sortBy,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                productService.browsePublicProducts(search, categoryId, shgId, minPrice, maxPrice, sortBy, page, size)));
    }

    @GetMapping("/api/products/{id}")
    public ResponseEntity<ApiResponse<ProductDto>> getProduct(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(productService.getPublicProductById(id)));
    }

    @GetMapping("/api/categories")
    public ResponseEntity<ApiResponse<List<CategoryDto>>> getCategories() {
        return ResponseEntity.ok(ApiResponse.ok(productService.getActiveCategories()));
    }

    @GetMapping("/api/reviews/product/{productId}")
    public ResponseEntity<ApiResponse<List<ReviewDto>>> getReviews(@PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.ok(productService.getProductReviews(productId)));
    }

    @PostMapping("/api/reviews/product/{productId}")
    public ResponseEntity<ApiResponse<ReviewDto>> submitReview(
            @PathVariable Long productId, @Valid @RequestBody ReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Review submitted",
                        productService.addOrUpdateReview(SecurityUtils.getCurrentUserId(), productId, request)));
    }
}
