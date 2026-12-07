package com.mahila.portal.service;

import com.mahila.portal.dto.customer.AddressDto;
import com.mahila.portal.dto.customer.AddressRequest;
import com.mahila.portal.dto.customer.CustomerProfileDto;
import com.mahila.portal.dto.customer.UpdateProfileRequest;

import java.util.List;

public interface CustomerService {
    CustomerProfileDto getProfile(Long userId);
    CustomerProfileDto updateProfile(Long userId, UpdateProfileRequest request);
    List<AddressDto> getAddresses(Long userId);
    AddressDto addAddress(Long userId, AddressRequest request);
    AddressDto updateAddress(Long userId, Long addressId, AddressRequest request);
    void deleteAddress(Long userId, Long addressId);
}
