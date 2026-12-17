package com.ebookstore.controller;

import com.ebookstore.dto.OrderDTOs.*;
import com.ebookstore.service.OrderService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @Test
    @DisplayName("GET /api/orders should return user order history with cancellation status")
    void testGetOrderHistory() throws Exception {
        OrderSummaryDTO summary = OrderSummaryDTO.builder()
                .id(1L)
                .orderNumber("ORD-2026-89412")
                .orderDate(LocalDateTime.now())
                .status("CONFIRMED")
                .totalAmount(BigDecimal.valueOf(86.38))
                .itemCount(2)
                .canCancel(true)
                .hoursRemainingToCancel(48.0)
                .build();

        when(orderService.getUserOrders(1L)).thenReturn(List.of(summary));

        mockMvc.perform(get("/api/orders")
                .header("X-User-Id", "1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].orderNumber").value("ORD-2026-89412"))
                .andExpect(jsonPath("$[0].canCancel").value(true));
    }

    @Test
    @DisplayName("POST /api/orders/1/cancel should cancel order within 48 hours")
    void testCancelOrderWithin48Hours() throws Exception {
        CancelOrderResponse cancelResponse = CancelOrderResponse.builder()
                .orderId(1L)
                .orderNumber("ORD-2026-89412")
                .status("CANCELED")
                .refundAmount(BigDecimal.valueOf(86.38))
                .pointsRestored(100)
                .message("Order canceled successfully within 48 hours. Refund initiated.")
                .build();

        when(orderService.cancelOrder(eq(1L), eq(1L), any())).thenReturn(cancelResponse);

        mockMvc.perform(post("/api/orders/1/cancel")
                .header("X-User-Id", "1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELED"))
                .andExpect(jsonPath("$.refundAmount").value(86.38))
                .andExpect(jsonPath("$.pointsRestored").value(100));
    }
}
