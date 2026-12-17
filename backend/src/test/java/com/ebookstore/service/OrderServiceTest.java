package com.ebookstore.service;

import com.ebookstore.dto.AddressDTOs.AddressDTO;
import com.ebookstore.dto.OrderDTOs.*;
import com.ebookstore.entity.*;
import com.ebookstore.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private OrderItemRepository orderItemRepository;
    @Mock
    private CartItemRepository cartItemRepository;
    @Mock
    private AddressRepository addressRepository;
    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private BookRepository bookRepository;
    @Mock
    private GiftPointsService giftPointsService;
    @Mock
    private CartService cartService;
    @Mock
    private AddressService addressService;

    @InjectMocks
    private OrderService orderService;

    private User testUser;
    private Address testAddress;
    private Book testBook;
    private CartItem testCartItem;

    @BeforeEach
    void setUp() {
        testUser = User.builder().id(1L).email("john.doe@example.com").fullName("John Doe").build();
        testAddress = Address.builder().id(1L).user(testUser).recipientName("John Doe").streetAddress("123 Tech Blvd").city("San Francisco").state("CA").postalCode("94107").country("United States").build();
        testBook = Book.builder().id(1L).title("Designing Machine Learning Systems").price(BigDecimal.valueOf(44.99)).stockQuantity(10).build();
        testCartItem = CartItem.builder().id(1L).user(testUser).book(testBook).quantity(2).build();
    }

    @Test
    @DisplayName("Checkout should calculate correct discount from gift points and create order")
    void testCheckoutWithPointsRedemption() {
        CheckoutRequest req = CheckoutRequest.builder()
                .shippingAddressId(1L)
                .paymentMethod("CREDIT_CARD")
                .redeemPoints(100) // $10.00 discount
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(addressRepository.findById(1L)).thenReturn(Optional.of(testAddress));
        when(cartItemRepository.findByUserIdOrderByAddedAtDesc(1L)).thenReturn(List.of(testCartItem));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order o = invocation.getArgument(0);
            o.setId(100L);
            return o;
        });
        when(addressService.mapToDTO(any())).thenReturn(AddressDTO.builder().recipientName("John Doe").build());

        OrderConfirmationDTO confirmation = orderService.checkout(1L, req);

        assertNotNull(confirmation);
        assertEquals("CONFIRMED", confirmation.getStatus());
        assertEquals(BigDecimal.valueOf(89.98), confirmation.getSubtotal()); // 44.99 * 2
        assertEquals(BigDecimal.valueOf(10.00).setScale(2), confirmation.getDiscountFromPoints());
        assertTrue(confirmation.getCanCancel());

        verify(cartItemRepository, times(1)).deleteByUserId(1L);
        verify(giftPointsService, times(1)).deductPoints(1L, 100);
    }

    @Test
    @DisplayName("Cancel order within 48h should update status, restore points, and replenish stock")
    void testCancelOrderWithin48Hours() {
        Order activeOrder = Order.builder()
                .id(1L)
                .orderNumber("ORD-2026-89412")
                .user(testUser)
                .shippingAddress(testAddress)
                .subtotal(BigDecimal.valueOf(89.98))
                .totalAmount(BigDecimal.valueOf(86.38))
                .pointsRedeemed(100)
                .status("CONFIRMED")
                .orderDate(LocalDateTime.now())
                .items(List.of(OrderItem.builder().book(testBook).quantity(2).build()))
                .build();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(activeOrder));

        CancelOrderResponse response = orderService.cancelOrder(1L, 1L, new CancelOrderRequest("Changed mind"));

        assertNotNull(response);
        assertEquals("CANCELED", response.getStatus());
        assertEquals(BigDecimal.valueOf(86.38), response.getRefundAmount());
        assertEquals(100, response.getPointsRestored());

        verify(orderRepository, times(1)).save(activeOrder);
        verify(giftPointsService, times(1)).addPoints(1L, 100);
        verify(bookRepository, times(1)).save(testBook);
    }
}
