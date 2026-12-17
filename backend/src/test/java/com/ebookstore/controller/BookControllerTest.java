package com.ebookstore.controller;

import com.ebookstore.dto.BookDTOs.BookDTO;
import com.ebookstore.dto.BookDTOs.BookDetailDTO;
import com.ebookstore.service.BookService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @Test
    @DisplayName("GET /api/books should return book catalog")
    void testGetBooks() throws Exception {
        BookDTO book = BookDTO.builder()
                .id(1L)
                .title("Designing Machine Learning Systems")
                .author("Chip Huyen")
                .isbn("978-1098107963")
                .price(BigDecimal.valueOf(44.99))
                .rating(BigDecimal.valueOf(4.85))
                .reviewsCount(342)
                .stockQuantity(35)
                .categoryName("Artificial Intelligence & Data Science")
                .brandName("O'Reilly Media")
                .deliveryEstimateDays("2-3 Business Days")
                .tentativeDeliveryDate("Dec 19, 2026")
                .build();

        when(bookService.getBooks(any(), any(), any(), any(), any())).thenReturn(List.of(book));

        mockMvc.perform(get("/api/books")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Designing Machine Learning Systems"))
                .andExpect(jsonPath("$[0].price").value(44.99))
                .andExpect(jsonPath("$[0].tentativeDeliveryDate").value("Dec 19, 2026"));
    }

    @Test
    @DisplayName("GET /api/books/1 should return book details with tentative delivery date")
    void testGetBookById() throws Exception {
        BookDetailDTO detail = BookDetailDTO.builder()
                .id(1L)
                .title("Designing Machine Learning Systems")
                .author("Chip Huyen")
                .isbn("978-1098107963")
                .description("An iterative process for production ML")
                .price(BigDecimal.valueOf(44.99))
                .rating(BigDecimal.valueOf(4.85))
                .reviewsCount(342)
                .stockQuantity(35)
                .deliveryEstimateDays("2-3 Business Days")
                .tentativeDeliveryDate("Dec 19, 2026")
                .build();

        when(bookService.getBookById(1L)).thenReturn(detail);

        mockMvc.perform(get("/api/books/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Designing Machine Learning Systems"))
                .andExpect(jsonPath("$.isbn").value("978-1098107963"));
    }
}
