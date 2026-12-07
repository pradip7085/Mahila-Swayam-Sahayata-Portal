package com.mahila.portal.controller;

import com.mahila.portal.dto.ApiResponse;
import com.mahila.portal.dto.customer.AddressDto;
import com.mahila.portal.dto.customer.AddressRequest;
import com.mahila.portal.dto.customer.CustomerProfileDto;
import com.mahila.portal.dto.customer.UpdateProfileRequest;
import com.mahila.portal.service.CustomerService;
import com.mahila.portal.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<CustomerProfileDto>> getProfile() {
        return ResponseEntity.ok(ApiResponse.ok(customerService.getProfile(SecurityUtils.getCurrentUserId())));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<CustomerProfileDto>> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Profile updated",
                customerService.updateProfile(SecurityUtils.getCurrentUserId(), request)));
    }

    @GetMapping("/addresses")
    public ResponseEntity<ApiResponse<List<AddressDto>>> getAddresses() {
        return ResponseEntity.ok(ApiResponse.ok(customerService.getAddresses(SecurityUtils.getCurrentUserId())));
    }

    @PostMapping("/addresses")
    public ResponseEntity<ApiResponse<AddressDto>> addAddress(@Valid @RequestBody AddressRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Address saved",
                        customerService.addAddress(SecurityUtils.getCurrentUserId(), request)));
    }

    @PutMapping("/addresses/{id}")
    public ResponseEntity<ApiResponse<AddressDto>> updateAddress(
            @PathVariable Long id, @Valid @RequestBody AddressRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Address updated",
                customerService.updateAddress(SecurityUtils.getCurrentUserId(), id, request)));
    }

    @DeleteMapping("/addresses/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(@PathVariable Long id) {
        customerService.deleteAddress(SecurityUtils.getCurrentUserId(), id);
        return ResponseEntity.ok(ApiResponse.ok("Address deleted", null));
    }
}
