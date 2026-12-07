package com.mahila.portal.service.impl;

import com.mahila.portal.dto.customer.AddressDto;
import com.mahila.portal.dto.customer.AddressRequest;
import com.mahila.portal.dto.customer.CustomerProfileDto;
import com.mahila.portal.dto.customer.UpdateProfileRequest;
import com.mahila.portal.entity.Address;
import com.mahila.portal.entity.User;
import com.mahila.portal.exception.ResourceNotFoundException;
import com.mahila.portal.mapper.PortalMapper;
import com.mahila.portal.repository.AddressRepository;
import com.mahila.portal.repository.UserRepository;
import com.mahila.portal.service.CustomerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final PortalMapper mapper;

    public CustomerServiceImpl(UserRepository userRepository, AddressRepository addressRepository, PortalMapper mapper) {
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerProfileDto getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        return mapper.toCustomerProfile(user);
    }

    @Override
    @Transactional
    public CustomerProfileDto updateProfile(Long userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        user.setFullName(request.getFullName().trim());
        user.setPhone(request.getPhone().trim());
        user.setPreferredLanguage("mr".equalsIgnoreCase(request.getPreferredLanguage()) ? "mr" : "en");
        return mapper.toCustomerProfile(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressDto> getAddresses(Long userId) {
        return addressRepository.findByUserIdOrderByDefaultAddressDescCreatedAtDesc(userId)
                .stream()
                .map(mapper::toAddressDto)
                .toList();
    }

    @Override
    @Transactional
    public AddressDto addAddress(Long userId, AddressRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        if (request.isDefaultAddress()) {
            clearDefaultAddresses(userId);
        }

        Address address = new Address();
        address.setUser(user);
        applyAddressFields(address, request);
        return mapper.toAddressDto(addressRepository.save(address));
    }

    @Override
    @Transactional
    public AddressDto updateAddress(Long userId, Long addressId, AddressRequest request) {
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found."));

        if (request.isDefaultAddress()) {
            clearDefaultAddresses(userId);
        }

        applyAddressFields(address, request);
        return mapper.toAddressDto(addressRepository.save(address));
    }

    @Override
    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found."));
        addressRepository.delete(address);
    }

    private void clearDefaultAddresses(Long userId) {
        List<Address> existing = addressRepository.findByUserIdOrderByDefaultAddressDescCreatedAtDesc(userId);
        for (Address addr : existing) {
            if (addr.isDefaultAddress()) {
                addr.setDefaultAddress(false);
                addressRepository.save(addr);
            }
        }
    }

    private void applyAddressFields(Address address, AddressRequest request) {
        address.setRecipientName(request.getRecipientName().trim());
        address.setPhone(request.getPhone().trim());
        address.setAddressLine1(request.getAddressLine1().trim());
        address.setAddressLine2(request.getAddressLine2());
        address.setVillageOrCity(request.getVillageOrCity().trim());
        address.setTaluka(request.getTaluka());
        address.setDistrict(request.getDistrict().trim());
        address.setState(request.getState() != null && !request.getState().isBlank() ? request.getState().trim() : "Maharashtra");
        address.setPincode(request.getPincode().trim());
        address.setLandmark(request.getLandmark());
        address.setDefaultAddress(request.isDefaultAddress());
    }
}
