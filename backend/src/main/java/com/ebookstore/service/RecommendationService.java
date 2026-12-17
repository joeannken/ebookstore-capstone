package com.ebookstore.service;

import com.ebookstore.dto.BookDTOs.BookDTO;
import com.ebookstore.entity.Book;
import com.ebookstore.repository.BookRepository;
import com.ebookstore.repository.OrderItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final OrderItemRepository orderItemRepository;
    private final BookRepository bookRepository;
    private final BookService bookService;

    public List<BookDTO> getRecommendationsForUser(Long userId) {
        List<Long> purchasedCategoryIds = orderItemRepository.findPurchasedCategoryIdsByUserId(userId);

        if (purchasedCategoryIds.isEmpty()) {
            // Default to top-rated books when no order history exists yet
            return getTrendingRecommendations();
        }

        Set<Book> recommendedBooks = new LinkedHashSet<>();
        for (Long catId : purchasedCategoryIds) {
            List<Book> categoryBooks = bookRepository.findByCategoryId(catId);
            recommendedBooks.addAll(categoryBooks);
        }

        // Top up with trending books if less than 6
        if (recommendedBooks.size() < 6) {
            recommendedBooks.addAll(bookRepository.findTop8ByOrderByRatingDesc());
        }

        return recommendedBooks.stream()
                .limit(8)
                .map(bookService::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<BookDTO> getTrendingRecommendations() {
        return bookRepository.findTop8ByOrderByRatingDesc()
                .stream()
                .map(bookService::mapToDTO)
                .collect(Collectors.toList());
    }
}
