package com.foreverbloom.service;

import com.foreverbloom.dto.address.AddressRequest;
import com.foreverbloom.dto.address.AddressResponse;

import java.util.List;

public interface AddressService {

    List<AddressResponse> getMyAddresses();

    AddressResponse addAddress(AddressRequest request);

    AddressResponse updateAddress(Long addressId, AddressRequest request);

    void deleteAddress(Long addressId);
}
