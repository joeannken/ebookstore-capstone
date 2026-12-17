package com.ebookstore.service;

import com.ebookstore.dto.AddressDTOs;
import com.ebookstore.dto.CartDTOs;
import com.ebookstore.dto.CartDTOs.CartItemDTO;
import com.ebookstore.dto.OrderDTOs.*;
import com.ebookstore.entity.*;
import com.ebookstore.exception.BadRequestException;
import com.ebookstore.exception.ResourceNotFoundException;
import com.ebookstore.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartItemRepository cartItemRepository;
    private final AddressRepository addressRepository;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final GiftPointsService giftPointsService;
    private final CartService cartService;
    private final AddressService addressService;

    @Transactional
    public OrderConfirmationDTO checkout(Long userId, CheckoutRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        Address address = addressRepository.findById(req.getShippingAddressId())
                .orElseThrow(() -> new ResourceNotFoundException("Shipping address not found: " + req.getShippingAddressId()));

        List<CartItem> cartItems = cartItemRepository.findByUserIdOrderByAddedAtDesc(userId);
        if (cartItems.isEmpty()) {
            throw new BadRequestException("Cannot checkout with an empty shopping cart.");
        }

        // Validate stock
        for (CartItem ci : cartItems) {
            if (ci.getBook().getStockQuantity() < ci.getQuantity()) {
                throw new BadRequestException("Insufficient stock for book: " + ci.getBook().getTitle());
            }
        }

        BigDecimal subtotal = cartItems.stream()
                .map(ci -> ci.getBook().getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Gift points calculation
        int pointsToRedeem = req.getRedeemPoints() != null ? req.getRedeemPoints() : 0;
        BigDecimal pointsDiscount = BigDecimal.valueOf(pointsToRedeem).multiply(GiftPointsService.POINTS_RATE).setScale(2, RoundingMode.HALF_UP);
        if (pointsDiscount.compareTo(subtotal) > 0) {
            pointsDiscount = subtotal;
        }

        BigDecimal discountedSubtotal = subtotal.subtract(pointsDiscount);
        BigDecimal tax = discountedSubtotal.multiply(BigDecimal.valueOf(0.08)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal shipping = subtotal.compareTo(BigDecimal.valueOf(50)) >= 0 ? BigDecimal.ZERO : BigDecimal.valueOf(4.99);
        BigDecimal grandTotal = discountedSubtotal.add(tax).add(shipping);

        String orderNum = "ORD-" + System.currentTimeMillis() % 1000000 + "-" + (100 + new Random().nextInt(900));
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime deliveryDate = now.plusDays(3);

        Order order = Order.builder()
                .orderNumber(orderNum)
                .user(user)
                .shippingAddress(address)
                .subtotal(subtotal)
                .discountAmount(pointsDiscount)
                .taxAmount(tax)
                .shippingFee(shipping)
                .totalAmount(grandTotal)
                .pointsRedeemed(pointsToRedeem)
                .status("CONFIRMED")
                .orderDate(now)
                .estimatedDeliveryDate(deliveryDate)
                .build();

        order = orderRepository.save(order);

        List<OrderItem> orderItems = new ArrayList<>();
        List<CartItemDTO> responseItems = new ArrayList<>();

        for (CartItem ci : cartItems) {
            BigDecimal itemTotal = ci.getBook().getPrice().multiply(BigDecimal.valueOf(ci.getQuantity()));

            OrderItem oi = OrderItem.builder()
                    .order(order)
                    .book(ci.getBook())
                    .bookTitle(ci.getBook().getTitle())
                    .unitPrice(ci.getBook().getPrice())
                    .quantity(ci.getQuantity())
                    .totalPrice(itemTotal)
                    .build();
            orderItems.add(oi);

            responseItems.add(CartItemDTO.builder()
                    .id(ci.getId())
                    .bookId(ci.getBook().getId())
                    .title(ci.getBook().getTitle())
                    .author(ci.getBook().getAuthor())
                    .isbn(ci.getBook().getIsbn())
                    .unitPrice(ci.getBook().getPrice())
                    .quantity(ci.getQuantity())
                    .totalPrice(itemTotal)
                    .coverImageUrl(ci.getBook().getCoverImageUrl())
                    .deliveryEstimateDays(ci.getBook().getDeliveryEstimateDays())
                    .build());

            // Deduct book stock
            Book book = ci.getBook();
            book.setStockQuantity(book.getStockQuantity() - ci.getQuantity());
            bookRepository.save(book);
        }

        orderItemRepository.saveAll(orderItems);
        order.setItems(orderItems);

        // Record payment
        String txnId = "TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        Payment payment = Payment.builder()
                .order(order)
                .paymentMethod(req.getPaymentMethod().toUpperCase())
                .transactionId(txnId)
                .amount(grandTotal)
                .status("COMPLETED")
                .paymentDate(now)
                .build();
        paymentRepository.save(payment);

        // Deduct loyalty points and reward new purchase points (5% cashback in points)
        if (pointsToRedeem > 0) {
            giftPointsService.deductPoints(userId, pointsToRedeem);
        }
        int earnedPoints = grandTotal.multiply(BigDecimal.valueOf(1)).intValue(); // 1 point per $1 spent
        giftPointsService.addPoints(userId, earnedPoints);

        // Clear cart
        cartItemRepository.deleteByUserId(userId);

        return OrderConfirmationDTO.builder()
                .orderId(order.getId())
                .orderNumber(order.getOrderNumber())
                .status(order.getStatus())
                .orderDate(order.getOrderDate())
                .estimatedDeliveryDate(deliveryDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")))
                .subtotal(order.getSubtotal())
                .discountFromPoints(order.getDiscountAmount())
                .pointsRedeemed(order.getPointsRedeemed())
                .taxAmount(order.getTaxAmount())
                .shippingFee(order.getShippingFee())
                .totalAmountPaid(order.getTotalAmount())
                .transactionId(txnId)
                .paymentMethod(req.getPaymentMethod().toUpperCase())
                .cancellationDeadline(now.plusHours(48))
                .canCancel(true)
                .hoursRemainingToCancel(48.0)
                .items(responseItems)
                .shippingAddress(addressService.mapToDTO(address))
                .build();
    }

    public List<OrderSummaryDTO> getUserOrders(Long userId) {
        List<Order> orders = orderRepository.findByUserIdOrderByOrderDateDesc(userId);
        return orders.stream().map(this::mapToSummaryDTO).collect(Collectors.toList());
    }

    public OrderConfirmationDTO getOrderDetails(Long userId, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        if (!order.getUser().getId().equals(userId)) {
            throw new BadRequestException("Unauthorized access to order");
        }

        List<CartItemDTO> items = order.getItems().stream().map(oi -> CartItemDTO.builder()
                .id(oi.getId())
                .bookId(oi.getBook().getId())
                .title(oi.getBookTitle())
                .author(oi.getBook().getAuthor())
                .isbn(oi.getBook().getIsbn())
                .unitPrice(oi.getUnitPrice())
                .quantity(oi.getQuantity())
                .totalPrice(oi.getTotalPrice())
                .coverImageUrl(oi.getBook().getCoverImageUrl())
                .deliveryEstimateDays(oi.getBook().getDeliveryEstimateDays())
                .build()).collect(Collectors.toList());

        String txnId = paymentRepository.findByOrderId(orderId)
                .map(Payment::getTransactionId)
                .orElse("TXN-NA");

        String payMethod = paymentRepository.findByOrderId(orderId)
                .map(Payment::getPaymentMethod)
                .orElse("CREDIT_CARD");

        return OrderConfirmationDTO.builder()
                .orderId(order.getId())
                .orderNumber(order.getOrderNumber())
                .status(order.getStatus())
                .orderDate(order.getOrderDate())
                .estimatedDeliveryDate(order.getEstimatedDeliveryDate() != null
                        ? order.getEstimatedDeliveryDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy"))
                        : "Dec 19, 2026")
                .subtotal(order.getSubtotal())
                .discountFromPoints(order.getDiscountAmount())
                .pointsRedeemed(order.getPointsRedeemed())
                .taxAmount(order.getTaxAmount())
                .shippingFee(order.getShippingFee())
                .totalAmountPaid(order.getTotalAmount())
                .transactionId(txnId)
                .paymentMethod(payMethod)
                .cancellationDeadline(order.getOrderDate().plusHours(48))
                .canCancel(order.isCanCancel())
                .hoursRemainingToCancel(order.getHoursRemainingToCancel())
                .items(items)
                .shippingAddress(addressService.mapToDTO(order.getShippingAddress()))
                .build();
    }

    /**
     * Slide 3 & Slide 10: Cancel order within 48 hours
     */
    @Transactional
    public CancelOrderResponse cancelOrder(Long userId, Long orderId, CancelOrderRequest req) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        if (!order.getUser().getId().equals(userId)) {
            throw new BadRequestException("Unauthorized to cancel this order");
        }

        if (!order.isCanCancel()) {
            throw new BadRequestException("Order cannot be canceled. The 48-hour cancellation window has elapsed or order is already processed.");
        }

        order.setStatus("CANCELED");
        orderRepository.save(order);

        // Replenish book stock
        for (OrderItem oi : order.getItems()) {
            Book book = oi.getBook();
            book.setStockQuantity(book.getStockQuantity() + oi.getQuantity());
            bookRepository.save(book);
        }

        // Restore redeemed gift points
        if (order.getPointsRedeemed() > 0) {
            giftPointsService.addPoints(userId, order.getPointsRedeemed());
        }

        return CancelOrderResponse.builder()
                .orderId(order.getId())
                .orderNumber(order.getOrderNumber())
                .status("CANCELED")
                .refundAmount(order.getTotalAmount())
                .pointsRestored(order.getPointsRedeemed())
                .message("Order canceled successfully within 48 hours. Full refund of $" + order.getTotalAmount() + " initiated to original payment method.")
                .build();
    }

    /**
     * Slide 3 & Slide 6: Buy It Again feature (re-orders past items into current cart)
     */
    @Transactional
    public CartDTOs.CartSummaryDTO buyItAgain(Long userId, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        if (!order.getUser().getId().equals(userId)) {
            throw new BadRequestException("Unauthorized access to order");
        }

        for (OrderItem oi : order.getItems()) {
            cartService.addToCart(userId, CartDTOs.AddToCartRequest.builder()
                    .bookId(oi.getBook().getId())
                    .quantity(oi.getQuantity())
                    .build());
        }

        return cartService.getCart(userId);
    }

    private OrderSummaryDTO mapToSummaryDTO(Order order) {
        int count = order.getItems().stream().mapToInt(OrderItem::getQuantity).sum();
        String cover = order.getItems().isEmpty() ? null : order.getItems().get(0).getBook().getCoverImageUrl();
        String title = order.getItems().isEmpty() ? null : order.getItems().get(0).getBookTitle();

        return OrderSummaryDTO.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .orderDate(order.getOrderDate())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .itemCount(count)
                .canCancel(order.isCanCancel())
                .hoursRemainingToCancel(order.getHoursRemainingToCancel())
                .firstBookCover(cover)
                .firstBookTitle(title)
                .build();
    }
}
