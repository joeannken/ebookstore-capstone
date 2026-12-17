package com.bookstore.dto;

import com.bookstore.entity.Order;
import com.bookstore.entity.Payment;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDtos {

    public record AddressDto(
            @NotBlank(message = "recipientName is required") String recipientName,
            @NotBlank(message = "streetAddress is required") String streetAddress,
            @NotBlank(message = "city is required") String city,
            @NotBlank(message = "state is required") String state,
            @NotBlank(message = "postalCode is required") String postalCode,
            String phone) {
    }

    public record CheckoutRequest(
            @NotNull(message = "cartId is required") Long cartId,
            @NotNull(message = "shippingAddress is required") @Valid AddressDto shippingAddress) {
    }

    public record PaymentRequest(
            @NotNull(message = "paymentMethod is required")
            @Pattern(regexp = "CREDIT_CARD|DEBIT_CARD", message = "paymentMethod must be CREDIT_CARD or DEBIT_CARD")
            String paymentMethod,
            @NotBlank(message = "cardHolderName is required") String cardHolderName,
            @NotNull(message = "cardNumber is required")
            @Pattern(regexp = "\\d{12,19}", message = "cardNumber must be 12 to 19 digits") String cardNumber,
            @NotBlank(message = "expiry is required") String expiry,
            @NotNull(message = "cvv is required")
            @Pattern(regexp = "\\d{3,4}", message = "cvv must be 3 or 4 digits") String cvv) {
    }

    public record PaymentResponse(Long paymentId, String paymentMethod, BigDecimal amount, String status,
                                  String transactionId, LocalDateTime paymentDate) {

        public static PaymentResponse from(Payment p) {
            return new PaymentResponse(p.getPaymentId(), p.getPaymentMethod(), p.getAmount(),
                    p.getStatus(), p.getTransactionId(), p.getPaymentDate());
        }
    }

    public record OrderResponse(Long orderId, String orderNumber, Long cartId, String status,
                                BigDecimal totalAmount, AddressDto shippingAddress,
                                List<CartDtos.CartItemResponse> items, PaymentResponse payment,
                                LocalDateTime orderDate) {

        public static OrderResponse from(Order o, Payment payment) {
            AddressDto address = new AddressDto(o.getRecipientName(), o.getStreetAddress(), o.getCity(),
                    o.getState(), o.getPostalCode(), o.getPhone());
            List<CartDtos.CartItemResponse> items = o.getCart().getItems().stream()
                    .map(CartDtos.CartItemResponse::from).toList();
            return new OrderResponse(o.getOrderId(), o.getOrderNumber(), o.getCart().getCartId(), o.getStatus(),
                    o.getTotalAmount(), address, items,
                    payment == null ? null : PaymentResponse.from(payment), o.getOrderDate());
        }
    }

    public record FiltersResponse(List<String> categories, List<String> brands) {
    }
}
