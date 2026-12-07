package com.mahila.portal.controller;

import com.mahila.portal.dto.ApiResponse;
import com.mahila.portal.dto.auth.AuthResponse;
import com.mahila.portal.dto.auth.RegisterShgRequest;
import com.mahila.portal.dto.order.OrderDto;
import com.mahila.portal.dto.order.UpdateOrderStatusRequest;
import com.mahila.portal.dto.product.ProductDto;
import com.mahila.portal.dto.product.ProductRequest;
import com.mahila.portal.dto.shg.*;
import com.mahila.portal.service.*;
import com.mahila.portal.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
public class ShgController {

    private final AuthService authService;
    private final ShgService shgService;
    private final ProductService productService;
    private final OrderService orderService;
    private final FileStorageService fileStorageService;

    public ShgController(
            AuthService authService,
            ShgService shgService,
            ProductService productService,
            OrderService orderService,
            FileStorageService fileStorageService) {
        this.authService = authService;
        this.shgService = shgService;
        this.productService = productService;
        this.orderService = orderService;
        this.fileStorageService = fileStorageService;
    }

    // --- Public Directory Endpoints ---
    @GetMapping("/api/shgs/directory")
    public ResponseEntity<ApiResponse<List<ShgGroupDto>>> getDirectory(
            @RequestParam(required = false) String district) {
        return ResponseEntity.ok(ApiResponse.ok(shgService.getVerifiedShgDirectory(district)));
    }

    @GetMapping("/api/shgs/directory/{id}")
    public ResponseEntity<ApiResponse<ShgGroupDto>> getPublicShg(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(shgService.getPublicShgDetails(id)));
    }

    // --- Public SHG Registration ---
    @PostMapping("/api/shg/register")
    public ResponseEntity<ApiResponse<AuthResponse>> registerShg(@Valid @RequestBody RegisterShgRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("SHG registered and submitted for admin verification",
                        authService.registerShg(request)));
    }

    // --- Authenticated SHG Management ---
    @GetMapping("/api/shg/profile")
    @PreAuthorize("hasRole('SHG')")
    public ResponseEntity<ApiResponse<ShgGroupDto>> getMyProfile() {
        return ResponseEntity.ok(ApiResponse.ok(shgService.getMyShgProfile(SecurityUtils.getCurrentUserId())));
    }

    @PutMapping("/api/shg/profile")
    @PreAuthorize("hasRole('SHG')")
    public ResponseEntity<ApiResponse<ShgGroupDto>> updateMyProfile(
            @Valid @RequestBody UpdateShgProfileRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("SHG profile updated",
                shgService.updateMyShgProfile(SecurityUtils.getCurrentUserId(), request)));
    }

    @GetMapping("/api/shg/dashboard")
    @PreAuthorize("hasRole('SHG')")
    public ResponseEntity<ApiResponse<ShgDashboardDto>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.ok(shgService.getShgDashboard(SecurityUtils.getCurrentUserId())));
    }

    // --- SHG Members ---
    @GetMapping("/api/shg/members")
    @PreAuthorize("hasRole('SHG')")
    public ResponseEntity<ApiResponse<List<ShgMemberDto>>> getMembers() {
        return ResponseEntity.ok(ApiResponse.ok(shgService.getMembers(SecurityUtils.getCurrentUserId())));
    }

    @PostMapping("/api/shg/members")
    @PreAuthorize("hasRole('SHG')")
    public ResponseEntity<ApiResponse<ShgMemberDto>> addMember(@Valid @RequestBody ShgMemberRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Member added",
                        shgService.addMember(SecurityUtils.getCurrentUserId(), request)));
    }

    @PutMapping("/api/shg/members/{id}")
    @PreAuthorize("hasRole('SHG')")
    public ResponseEntity<ApiResponse<ShgMemberDto>> updateMember(
            @PathVariable Long id, @Valid @RequestBody ShgMemberRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Member updated",
                shgService.updateMember(SecurityUtils.getCurrentUserId(), id, request)));
    }

    @DeleteMapping("/api/shg/members/{id}")
    @PreAuthorize("hasRole('SHG')")
    public ResponseEntity<ApiResponse<Void>> removeMember(@PathVariable Long id) {
        shgService.removeMember(SecurityUtils.getCurrentUserId(), id);
        return ResponseEntity.ok(ApiResponse.ok("Member removed", null));
    }

    // --- SHG Products ---
    @GetMapping("/api/shg/products")
    @PreAuthorize("hasRole('SHG')")
    public ResponseEntity<ApiResponse<List<ProductDto>>> getMyProducts() {
        return ResponseEntity.ok(ApiResponse.ok(productService.getShgProducts(SecurityUtils.getCurrentUserId())));
    }

    @PostMapping("/api/shg/products")
    @PreAuthorize("hasRole('SHG')")
    public ResponseEntity<ApiResponse<ProductDto>> createProduct(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Product submitted for admin approval",
                        productService.createProduct(SecurityUtils.getCurrentUserId(), request)));
    }

    @PutMapping("/api/shg/products/{id}")
    @PreAuthorize("hasRole('SHG')")
    public ResponseEntity<ApiResponse<ProductDto>> updateProduct(
            @PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Product updated",
                productService.updateProduct(SecurityUtils.getCurrentUserId(), id, request)));
    }

    @DeleteMapping("/api/shg/products/{id}")
    @PreAuthorize("hasRole('SHG')")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(SecurityUtils.getCurrentUserId(), id);
        return ResponseEntity.ok(ApiResponse.ok("Product deactivated", null));
    }

    @PostMapping("/api/shg/products/{id}/images")
    @PreAuthorize("hasRole('SHG')")
    public ResponseEntity<ApiResponse<ProductDto>> uploadProductImages(
            @PathVariable Long id,
            @RequestParam("files") MultipartFile[] files) {
        List<String> urls = new ArrayList<>();
        for (MultipartFile file : files) {
            urls.add(fileStorageService.storeImage(file, "products"));
        }
        return ResponseEntity.ok(ApiResponse.ok("Images uploaded",
                productService.attachImages(SecurityUtils.getCurrentUserId(), id, urls)));
    }

    @PostMapping("/api/shg/upload")
    @PreAuthorize("hasRole('SHG')")
    public ResponseEntity<ApiResponse<Map<String, String>>> uploadShgAsset(
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "shg") String type) {
        String url = "document".equalsIgnoreCase(type)
                ? fileStorageService.storeDocument(file, "shg-docs")
                : fileStorageService.storeImage(file, "shg-logos");
        return ResponseEntity.ok(ApiResponse.ok("File uploaded", Map.of("url", url)));
    }

    // --- SHG Orders ---
    @GetMapping("/api/shg/orders")
    @PreAuthorize("hasRole('SHG')")
    public ResponseEntity<ApiResponse<List<OrderDto>>> getShgOrders() {
        return ResponseEntity.ok(ApiResponse.ok(orderService.getShgOrders(SecurityUtils.getCurrentUserId())));
    }

    @PutMapping("/api/shg/orders/{id}/status")
    @PreAuthorize("hasRole('SHG')")
    public ResponseEntity<ApiResponse<OrderDto>> updateOrderStatus(
            @PathVariable Long id, @Valid @RequestBody UpdateOrderStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Order status updated",
                orderService.updateOrderStatusByShg(SecurityUtils.getCurrentUserId(), id, request)));
    }
}
