package com.ebookstore.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

public class AddressDTOs {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AddressDTO {
        private Long id;
        private String recipientName;
        private String streetAddress;
        private String city;
        private String state;
        private String postalCode;
        private String country;
        private String phone;
        private Boolean isDefault;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AddressRequest {
        @NotBlank(message = "Recipient name is required")
        private String recipientName;

        @NotBlank(message = "Street address is required")
        private String streetAddress;

        @NotBlank(message = "City is required")
        private String city;

        @NotBlank(message = "State is required")
        private String state;

        @NotBlank(message = "Postal code is required")
        private String postalCode;

        private String country;
        private String phone;
        private Boolean isDefault;
    }
}
