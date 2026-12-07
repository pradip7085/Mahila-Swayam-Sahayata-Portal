package com.mahila.portal.controller;

import com.mahila.portal.dto.ApiResponse;
import com.mahila.portal.dto.admin.AdminDashboardDto;
import com.mahila.portal.dto.admin.RejectionReasonRequest;
import com.mahila.portal.dto.admin.UserSummaryDto;
import com.mahila.portal.dto.order.OrderDto;
import com.mahila.portal.dto.product.CategoryDto;
import com.mahila.portal.dto.product.CategoryRequest;
import com.mahila.portal.dto.product.ProductDto;
import com.mahila.portal.dto.shg.ShgGroupDto;
import com.mahila.portal.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<AdminDashboardDto>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getDashboardStats()));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserSummaryDto>>> getUsers() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAllUsers()));
    }

    @PutMapping("/users/{id}/status")
    public ResponseEntity<ApiResponse<UserSummaryDto>> toggleUserStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> body) {
        boolean active = Boolean.TRUE.equals(body.get("active"));
        return ResponseEntity.ok(ApiResponse.ok("User status updated",
                adminService.toggleUserActive(id, active)));
    }

    @GetMapping("/shgs")
    public ResponseEntity<ApiResponse<List<ShgGroupDto>>> getShgs(
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAllShgs(status)));
    }

    @PutMapping("/shgs/{id}/approve")
    public ResponseEntity<ApiResponse<ShgGroupDto>> approveShg(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("SHG approved", adminService.approveShg(id)));
    }

    @PutMapping("/shgs/{id}/reject")
    public ResponseEntity<ApiResponse<ShgGroupDto>> rejectShg(
            @PathVariable Long id,
            @Valid @RequestBody RejectionReasonRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("SHG rejected", adminService.rejectShg(id, request.getReason())));
    }

    @PutMapping("/shgs/{id}/suspend")
    public ResponseEntity<ApiResponse<ShgGroupDto>> suspendShg(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null ? body.get("reason") : "Suspended by admin";
        return ResponseEntity.ok(ApiResponse.ok("SHG suspended", adminService.suspendShg(id, reason)));
    }

    @GetMapping("/products")
    public ResponseEntity<ApiResponse<List<ProductDto>>> getProducts(
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAllProducts(status)));
    }

    @GetMapping("/products/pending")
    public ResponseEntity<ApiResponse<List<ProductDto>>> getPendingProducts() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAllProducts("PENDING")));
    }

    @PutMapping("/products/{id}/approve")
    public ResponseEntity<ApiResponse<ProductDto>> approveProduct(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Product approved", adminService.approveProduct(id)));
    }

    @PutMapping("/products/{id}/reject")
    public ResponseEntity<ApiResponse<ProductDto>> rejectProduct(
            @PathVariable Long id,
            @Valid @RequestBody RejectionReasonRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Product rejected", adminService.rejectProduct(id, request.getReason())));
    }

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<CategoryDto>>> getCategories() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAllCategories()));
    }

    @PostMapping("/categories")
    public ResponseEntity<ApiResponse<CategoryDto>> createCategory(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Category created", adminService.createCategory(request)));
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<ApiResponse<CategoryDto>> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Category updated", adminService.updateCategory(id, request)));
    }

    @GetMapping("/orders")
    public ResponseEntity<ApiResponse<List<OrderDto>>> getOrders() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAllOrders()));
    }

    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse<List<OrderDto.PaymentDto>>> getTransactions() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAllTransactions()));
    }
}
