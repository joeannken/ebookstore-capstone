package com.ebookstore.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDTOs {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CheckoutRequest {
        @NotNull(message = "Shipping address ID is required")
        private Long shippingAddressId;

        @NotNull(message = "Payment method is required")
        private String paymentMethod; // CREDIT_CARD, DEBIT_CARD, UPI, NET_BANKING, WALLET

        private Integer redeemPoints;
        private String cardNumber;
        private String cardExpiry;
        private String cardCvv;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OrderSummaryDTO {
        private Long id;
        private String orderNumber;
        private LocalDateTime orderDate;
        private String status;
        private BigDecimal totalAmount;
        private Integer itemCount;
        private Boolean canCancel;
        private Double hoursRemainingToCancel;
        private String firstBookCover;
        private String firstBookTitle;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OrderConfirmationDTO {
        private Long orderId;
        private String orderNumber;
        private String status;
        private LocalDateTime orderDate;
        private String estimatedDeliveryDate;
        private BigDecimal subtotal;
        private BigDecimal discountFromPoints;
        private Integer pointsRedeemed;
        private BigDecimal taxAmount;
        private BigDecimal shippingFee;
        private BigDecimal totalAmountPaid;
        private String transactionId;
        private String paymentMethod;
        private LocalDateTime cancellationDeadline;
        private Boolean canCancel;
        private Double hoursRemainingToCancel;
        private List<CartDTOs.CartItemDTO> items;
        private AddressDTOs.AddressDTO shippingAddress;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CancelOrderRequest {
        private String reason;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CancelOrderResponse {
        private Long orderId;
        private String orderNumber;
        private String status;
        private BigDecimal refundAmount;
        private Integer pointsRestored;
        private String message;
    }
}
