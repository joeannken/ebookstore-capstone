package com.ebookstore.service;

import com.ebookstore.dto.BookDTOs.*;
import com.ebookstore.entity.Book;
import com.ebookstore.exception.ResourceNotFoundException;
import com.ebookstore.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    public List<BookDTO> getBooks(Long categoryId, Long brandId, BigDecimal minPrice, BigDecimal maxPrice, String query) {
        List<Book> books = bookRepository.searchBooks(categoryId, brandId, minPrice, maxPrice, query);
        return books.stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    public BookDetailDTO getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + id));

        return BookDetailDTO.builder()
                .id(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .isbn(book.getIsbn())
                .description(book.getDescription())
                .price(book.getPrice())
                .rating(book.getRating())
                .reviewsCount(book.getReviewsCount())
                .stockQuantity(book.getStockQuantity())
                .coverImageUrl(book.getCoverImageUrl())
                .publicationYear(book.getPublicationYear())
                .categoryId(book.getCategory().getId())
                .categoryName(book.getCategory().getName())
                .brandId(book.getBrand().getId())
                .brandName(book.getBrand().getName())
                .deliveryEstimateDays(book.getDeliveryEstimateDays())
                .tentativeDeliveryDate(book.getTentativeDeliveryDate())
                .build();
    }

    public List<BookDTO> getRelatedBooks(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + bookId));

        List<Book> related = bookRepository.findTop6ByCategoryIdAndIdNot(book.getCategory().getId(), bookId);
        return related.stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    public BookDTO mapToDTO(Book book) {
        return BookDTO.builder()
                .id(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .isbn(book.getIsbn())
                .price(book.getPrice())
                .rating(book.getRating())
                .reviewsCount(book.getReviewsCount())
                .stockQuantity(book.getStockQuantity())
                .coverImageUrl(book.getCoverImageUrl())
                .categoryId(book.getCategory().getId())
                .categoryName(book.getCategory().getName())
                .brandId(book.getBrand().getId())
                .brandName(book.getBrand().getName())
                .deliveryEstimateDays(book.getDeliveryEstimateDays())
                .tentativeDeliveryDate(book.getTentativeDeliveryDate())
                .build();
    }
}
