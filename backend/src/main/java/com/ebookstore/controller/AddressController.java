package com.ebookstore.controller;

import com.ebookstore.dto.AddressDTOs.*;
import com.ebookstore.service.AddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
@Tag(name = "Delivery Addresses", description = "Shipping address management for checkout")
@SecurityRequirement(name = "BearerAuth")
public class AddressController {

    private final AddressService addressService;

    private Long resolveUserId(Authentication auth, Long headerUserId) {
        if (headerUserId != null) return headerUserId;
        if (auth != null && auth.getCredentials() instanceof Long) {
            return (Long) auth.getCredentials();
        }
        return 1L;
    }

    @GetMapping
    @Operation(summary = "Get user delivery addresses")
    public ResponseEntity<List<AddressDTO>> getUserAddresses(
            Authentication auth,
            @RequestHeader(value = "X-User-Id", required = false) Long headerUserId) {
        Long userId = resolveUserId(auth, headerUserId);
        return ResponseEntity.ok(addressService.getUserAddresses(userId));
    }

    @PostMapping
    @Operation(summary = "Add a new delivery address")
    public ResponseEntity<AddressDTO> createAddress(
            Authentication auth,
            @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @Valid @RequestBody AddressRequest req) {
        Long userId = resolveUserId(auth, headerUserId);
        return ResponseEntity.status(HttpStatus.CREATED).body(addressService.createAddress(userId, req));
    }
}
