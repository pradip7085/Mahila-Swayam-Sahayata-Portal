package com.mahila.portal.service;

import com.mahila.portal.dto.product.*;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService {
    Page<ProductDto> browsePublicProducts(String search, Long categoryId, Long shgId,
                                            BigDecimal minPrice, BigDecimal maxPrice,
                                            String sortBy, int page, int size);
    ProductDto getPublicProductById(Long productId);
    List<ProductDto> getShgProducts(Long userId);
    ProductDto createProduct(Long userId, ProductRequest request);
    ProductDto updateProduct(Long userId, Long productId, ProductRequest request);
    void deleteProduct(Long userId, Long productId);
    ProductDto attachImages(Long userId, Long productId, List<String> imageUrls);
    List<CategoryDto> getActiveCategories();
    List<ReviewDto> getProductReviews(Long productId);
    ReviewDto addOrUpdateReview(Long userId, Long productId, ReviewRequest request);
}
