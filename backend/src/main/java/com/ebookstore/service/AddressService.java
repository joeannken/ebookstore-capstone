package com.ebookstore.service;

import com.ebookstore.dto.AddressDTOs.*;
import com.ebookstore.entity.Address;
import com.ebookstore.entity.User;
import com.ebookstore.exception.ResourceNotFoundException;
import com.ebookstore.repository.AddressRepository;
import com.ebookstore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public List<AddressDTO> getUserAddresses(Long userId) {
        return addressRepository.findByUserIdOrderByIdAsc(userId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public AddressDTO createAddress(Long userId, AddressRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        List<Address> existing = addressRepository.findByUserIdOrderByIdAsc(userId);
        boolean isDefault = existing.isEmpty() || Boolean.TRUE.equals(req.getIsDefault());

        if (isDefault && !existing.isEmpty()) {
            for (Address addr : existing) {
                addr.setIsDefault(false);
                addressRepository.save(addr);
            }
        }

        Address address = Address.builder()
                .user(user)
                .recipientName(req.getRecipientName().trim())
                .streetAddress(req.getStreetAddress().trim())
                .city(req.getCity().trim())
                .state(req.getState().trim())
                .postalCode(req.getPostalCode().trim())
                .country(req.getCountry() != null ? req.getCountry().trim() : "United States")
                .phone(req.getPhone())
                .isDefault(isDefault)
                .build();

        address = addressRepository.save(address);
        return mapToDTO(address);
    }

    public AddressDTO mapToDTO(Address address) {
        return AddressDTO.builder()
                .id(address.getId())
                .recipientName(address.getRecipientName())
                .streetAddress(address.getStreetAddress())
                .city(address.getCity())
                .state(address.getState())
                .postalCode(address.getPostalCode())
                .country(address.getCountry())
                .phone(address.getPhone())
                .isDefault(address.getIsDefault())
                .build();
    }
}
