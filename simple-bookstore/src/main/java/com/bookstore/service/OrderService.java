package com.bookstore.service;

import com.bookstore.dto.OrderDtos.AddressDto;
import com.bookstore.dto.OrderDtos.CheckoutRequest;
import com.bookstore.dto.OrderDtos.OrderResponse;
import com.bookstore.dto.OrderDtos.PaymentRequest;
import com.bookstore.entity.Cart;
import com.bookstore.entity.CartItem;
import com.bookstore.entity.Order;
import com.bookstore.entity.Payment;
import com.bookstore.exception.BadRequestException;
import com.bookstore.exception.ConflictException;
import com.bookstore.exception.NotFoundException;
import com.bookstore.repository.CartRepository;
import com.bookstore.repository.OrderRepository;
import com.bookstore.repository.PaymentRepository;
import com.bookstore.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Year;

@Service
@Transactional
public class OrderService {

    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final ProductRepository productRepository;
    private final PaymentService paymentService;

    public OrderService(CartRepository cartRepository, OrderRepository orderRepository,
                        PaymentRepository paymentRepository, ProductRepository productRepository,
                        PaymentService paymentService) {
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.productRepository = productRepository;
        this.paymentService = paymentService;
    }

    /** Checkout: validate the cart, stock and address, then create a PENDING order. */
    public OrderResponse checkout(CheckoutRequest req) {
        Cart cart = cartRepository.findById(req.cartId())
                .orElseThrow(() -> new NotFoundException("Cart not found: " + req.cartId()));

        if (!"ACTIVE".equals(cart.getStatus()) || orderRepository.existsByCartCartId(cart.getCartId())) {
            throw new ConflictException("An order already exists for cart " + cart.getCartId());
        }
        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }
        verifyStock(cart);

        AddressDto a = req.shippingAddress();
        Order order = new Order();
        order.setCart(cart);
        order.setTotalAmount(total(cart));
        order.setRecipientName(a.recipientName());
        order.setStreetAddress(a.streetAddress());
        order.setCity(a.city());
        order.setState(a.state());
        order.setPostalCode(a.postalCode());
        order.setPhone(a.phone());
        order.setOrderNumber("TEMP-" + System.nanoTime()); // replaced below once the ID is known
        order = orderRepository.save(order);
        order.setOrderNumber(String.format("ORD-%d-%05d", Year.now().getValue(), order.getOrderId()));

        return OrderResponse.from(order, null);
    }

    /** Payment: charge the order. On success confirm it, reduce stock and close the cart. */
    public OrderResponse pay(Long orderId, PaymentRequest req) {
        Order order = findOrder(orderId);

        if (paymentRepository.findByOrderOrderId(orderId).isPresent()) {
            throw new ConflictException("Order " + orderId + " is already paid");
        }
        verifyStock(order.getCart());

        // Throws PaymentDeclinedException (HTTP 402) and saves nothing if declined.
        String transactionId = paymentService.charge(order.getTotalAmount(), req);

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setPaymentMethod(req.paymentMethod());
        payment.setAmount(order.getTotalAmount());
        payment.setStatus("SUCCESS");
        payment.setTransactionId(transactionId);
        payment = paymentRepository.save(payment);

        for (CartItem item : order.getCart().getItems()) {
            var product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
            productRepository.save(product);
        }
        order.getCart().setStatus("CHECKED_OUT");
        order.setStatus("CONFIRMED");

        return OrderResponse.from(order, payment);
    }

    /** Order confirmation: read an order back. */
    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long orderId) {
        Order order = findOrder(orderId);
        Payment payment = paymentRepository.findByOrderOrderId(orderId).orElse(null);
        return OrderResponse.from(order, payment);
    }

    // ---- helpers ----

    private Order findOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found: " + orderId));
    }

    private BigDecimal total(Cart cart) {
        return cart.getItems().stream().map(CartItem::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void verifyStock(Cart cart) {
        for (CartItem item : cart.getItems()) {
            if (item.getQuantity() > item.getProduct().getStockQuantity()) {
                throw new ConflictException("Not enough stock for '" + item.getProduct().getTitle()
                        + "'. Available: " + item.getProduct().getStockQuantity());
            }
        }
    }
}
