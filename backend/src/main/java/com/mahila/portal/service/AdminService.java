package com.mahila.portal.service;

import com.mahila.portal.dto.admin.AdminDashboardDto;
import com.mahila.portal.dto.admin.UserSummaryDto;
import com.mahila.portal.dto.order.OrderDto;
import com.mahila.portal.dto.product.CategoryDto;
import com.mahila.portal.dto.product.CategoryRequest;
import com.mahila.portal.dto.product.ProductDto;
import com.mahila.portal.dto.shg.ShgGroupDto;

import java.util.List;

public interface AdminService {
    AdminDashboardDto getDashboardStats();
    List<UserSummaryDto> getAllUsers();
    UserSummaryDto toggleUserActive(Long userId, boolean active);
    List<ShgGroupDto> getAllShgs(String statusFilter);
    ShgGroupDto approveShg(Long shgId);
    ShgGroupDto rejectShg(Long shgId, String reason);
    ShgGroupDto suspendShg(Long shgId, String reason);
    List<ProductDto> getAllProducts(String statusFilter);
    ProductDto approveProduct(Long productId);
    ProductDto rejectProduct(Long productId, String reason);
    List<CategoryDto> getAllCategories();
    CategoryDto createCategory(CategoryRequest request);
    CategoryDto updateCategory(Long categoryId, CategoryRequest request);
    List<OrderDto> getAllOrders();
    List<OrderDto.PaymentDto> getAllTransactions();
}
