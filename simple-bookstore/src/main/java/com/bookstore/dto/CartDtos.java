package com.bookstore.dto;

import com.bookstore.entity.Cart;
import com.bookstore.entity.CartItem;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public class CartDtos {

    public record AddItemRequest(
            @NotNull(message = "productId is required") Long productId,
            @Min(value = 1, message = "quantity must be at least 1") int quantity) {
    }

    public record UpdateItemRequest(
            @Min(value = 1, message = "quantity must be at least 1") int quantity) {
    }

    public record CartItemResponse(Long cartItemId, Long productId, String title, String coverImageUrl,
                                   int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {

        public static CartItemResponse from(CartItem i) {
            return new CartItemResponse(i.getCartItemId(), i.getProduct().getProductId(),
                    i.getProduct().getTitle(), i.getProduct().getCoverImageUrl(),
                    i.getQuantity(), i.getUnitPrice(), i.lineTotal());
        }
    }

    public record CartResponse(Long cartId, String status, List<CartItemResponse> items, BigDecimal totalAmount) {

        public static CartResponse from(Cart cart) {
            List<CartItemResponse> items = cart.getItems().stream().map(CartItemResponse::from).toList();
            BigDecimal total = items.stream().map(CartItemResponse::lineTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            return new CartResponse(cart.getCartId(), cart.getStatus(), items, total);
        }
    }
}
