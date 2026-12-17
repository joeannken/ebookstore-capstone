package com.ebookstore.controller;

import com.ebookstore.dto.BookDTOs.*;
import com.ebookstore.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
@Tag(name = "Books & Catalog", description = "Book discovery, category filtering, search, and related items")
public class BookController {

    private final BookService bookService;

    @GetMapping
    @Operation(summary = "Search & filter books by category, brand, price, or text query")
    public ResponseEntity<List<BookDTO>> getBooks(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String query) {
        return ResponseEntity.ok(bookService.getBooks(categoryId, brandId, minPrice, maxPrice, query));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get single book details with tentative delivery date")
    public ResponseEntity<BookDetailDTO> getBookById(@PathVariable Long id) {
        return ResponseEntity.ok(bookService.getBookById(id));
    }

    @GetMapping("/{id}/related")
    @Operation(summary = "Get related books in the same category")
    public ResponseEntity<List<BookDTO>> getRelatedBooks(@PathVariable Long id) {
        return ResponseEntity.ok(bookService.getRelatedBooks(id));
    }
}
