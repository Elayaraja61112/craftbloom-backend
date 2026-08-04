package com.foreverbloom.service.impl;

import com.foreverbloom.dto.address.AddressRequest;
import com.foreverbloom.dto.address.AddressResponse;
import com.foreverbloom.entity.Address;
import com.foreverbloom.entity.User;
import com.foreverbloom.exception.ResourceNotFoundException;
import com.foreverbloom.repository.AddressRepository;
import com.foreverbloom.security.SecurityUtils;
import com.foreverbloom.service.AddressService;
import com.foreverbloom.util.DtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final SecurityUtils securityUtils;
    private final DtoMapper dtoMapper;

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> getMyAddresses() {
        return addressRepository.findByUserId(securityUtils.getCurrentUserId()).stream()
                .map(dtoMapper::toAddressResponse)
                .toList();
    }

    @Override
    @Transactional
    public AddressResponse addAddress(AddressRequest request) {
        User user = securityUtils.getCurrentUser();
        boolean isFirst = addressRepository.countByUserId(user.getId()) == 0;

        Address address = Address.builder()
                .user(user)
                .fullName(request.fullName())
                .phone(request.phone())
                .addressLine1(request.addressLine1())
                .addressLine2(request.addressLine2())
                .city(request.city())
                .state(request.state())
                .postalCode(request.postalCode())
                .country(request.country())
                .defaultAddress(request.defaultAddress() || isFirst)
                .build();

        if (address.isDefaultAddress()) {
            clearOtherDefaults(user.getId(), null);
        }

        return dtoMapper.toAddressResponse(addressRepository.save(address));
    }

    @Override
    @Transactional
    public AddressResponse updateAddress(Long addressId, AddressRequest request) {
        Address address = getOwnedAddressOrThrow(addressId);

        address.setFullName(request.fullName());
        address.setPhone(request.phone());
        address.setAddressLine1(request.addressLine1());
        address.setAddressLine2(request.addressLine2());
        address.setCity(request.city());
        address.setState(request.state());
        address.setPostalCode(request.postalCode());
        address.setCountry(request.country());

        if (request.defaultAddress() && !address.isDefaultAddress()) {
            clearOtherDefaults(address.getUser().getId(), addressId);
            address.setDefaultAddress(true);
        } else if (!request.defaultAddress() && address.isDefaultAddress()) {
            address.setDefaultAddress(false);
            promoteFirstAddress(address.getUser().getId(), addressId);
        }

        return dtoMapper.toAddressResponse(addressRepository.save(address));
    }

    @Override
    @Transactional
    public void deleteAddress(Long addressId) {
        Address address = getOwnedAddressOrThrow(addressId);
        boolean wasDefault = address.isDefaultAddress();
        addressRepository.delete(address);
        if (wasDefault) {
            promoteFirstAddress(securityUtils.getCurrentUserId(), addressId);
        }
    }

    private Address getOwnedAddressOrThrow(Long addressId) {
        Long userId = securityUtils.getCurrentUserId();
        return addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", "id", addressId));
    }

    private void clearOtherDefaults(Long userId, Long exceptAddressId) {
        addressRepository.findByUserId(userId).forEach(existing -> {
            if (existing.isDefaultAddress() && !existing.getId().equals(exceptAddressId)) {
                existing.setDefaultAddress(false);
                addressRepository.save(existing);
            }
        });
    }

    private void promoteFirstAddress(Long userId, Long exceptAddressId) {
        addressRepository.findByUserId(userId).stream()
                .filter(existing -> !existing.getId().equals(exceptAddressId))
                .findFirst()
                .ifPresent(first -> {
                    first.setDefaultAddress(true);
                    addressRepository.save(first);
                });
    }
}
