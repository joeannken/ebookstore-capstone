package com.ebookstore.controller;

import com.ebookstore.dto.CartDTOs;
import com.ebookstore.dto.OrderDTOs.*;
import com.ebookstore.service.OrderService;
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
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders & Checkout", description = "Order placement, history, Buy It Again, and 48-Hour cancellation")
@SecurityRequirement(name = "BearerAuth")
public class OrderController {

    private final OrderService orderService;

    private Long resolveUserId(Authentication auth, Long headerUserId) {
        if (headerUserId != null) return headerUserId;
        if (auth != null && auth.getCredentials() instanceof Long) {
            return (Long) auth.getCredentials();
        }
        return 1L;
    }

    @PostMapping("/checkout")
    @Operation(summary = "Commit order purchase with gift points and payment method")
    public ResponseEntity<OrderConfirmationDTO> checkout(
            Authentication auth,
            @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @Valid @RequestBody CheckoutRequest req) {
        Long userId = resolveUserId(auth, headerUserId);
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.checkout(userId, req));
    }

    @GetMapping
    @Operation(summary = "Get user order history with cancellation eligibility status")
    public ResponseEntity<List<OrderSummaryDTO>> getOrderHistory(
            Authentication auth,
            @RequestHeader(value = "X-User-Id", required = false) Long headerUserId) {
        Long userId = resolveUserId(auth, headerUserId);
        return ResponseEntity.ok(orderService.getUserOrders(userId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get specific order details")
    public ResponseEntity<OrderConfirmationDTO> getOrderById(
            Authentication auth,
            @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @PathVariable Long id) {
        Long userId = resolveUserId(auth, headerUserId);
        return ResponseEntity.ok(orderService.getOrderDetails(userId, id));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel order within 48 hours of purchase (Slide 3 & Slide 10)")
    public ResponseEntity<CancelOrderResponse> cancelOrder(
            Authentication auth,
            @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @PathVariable Long id,
            @RequestBody(required = false) CancelOrderRequest req) {
        Long userId = resolveUserId(auth, headerUserId);
        return ResponseEntity.ok(orderService.cancelOrder(userId, id, req != null ? req : new CancelOrderRequest()));
    }

    @PostMapping("/{id}/buy-again")
    @Operation(summary = "Re-add past order books to shopping cart (Slide 3 & Slide 6 'Buy It Again')")
    public ResponseEntity<CartDTOs.CartSummaryDTO> buyItAgain(
            Authentication auth,
            @RequestHeader(value = "X-User-Id", required = false) Long headerUserId,
            @PathVariable Long id) {
        Long userId = resolveUserId(auth, headerUserId);
        return ResponseEntity.ok(orderService.buyItAgain(userId, id));
    }
}
