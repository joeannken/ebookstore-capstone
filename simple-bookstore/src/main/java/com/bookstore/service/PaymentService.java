package com.bookstore.service;

import com.bookstore.dto.OrderDtos.PaymentRequest;
import com.bookstore.exception.PaymentDeclinedException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Mock payment gateway. No real money moves and card details are never stored.
 * Test rule: a card number ending in 0000 is declined; every other card is approved.
 */
@Service
public class PaymentService {

    /** Returns a transaction ID when approved, or throws PaymentDeclinedException. */
    public String charge(BigDecimal amount, PaymentRequest req) {
        if (req.cardNumber().endsWith("0000")) {
            throw new PaymentDeclinedException("Payment declined");
        }
        return "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
