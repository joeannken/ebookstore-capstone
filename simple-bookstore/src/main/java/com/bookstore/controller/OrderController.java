package com.bookstore.controller;

import com.bookstore.dto.OrderDtos.CheckoutRequest;
import com.bookstore.dto.OrderDtos.OrderResponse;
import com.bookstore.dto.OrderDtos.PaymentRequest;
import com.bookstore.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /** POST /api/orders : checkout, creates a PENDING order. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse checkout(@Valid @RequestBody CheckoutRequest req) {
        return orderService.checkout(req);
    }

    /** POST /api/orders/{orderId}/payment : pay, confirms the order. */
    @PostMapping("/{orderId}/payment")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse pay(@PathVariable Long orderId, @Valid @RequestBody PaymentRequest req) {
        return orderService.pay(orderId, req);
    }

    /** GET /api/orders/{orderId} : order confirmation. */
    @GetMapping("/{orderId}")
    public OrderResponse get(@PathVariable Long orderId) {
        return orderService.getOrder(orderId);
    }
}
