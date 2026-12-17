package com.ebookstore.service;

import com.ebookstore.dto.CartDTOs.*;
import com.ebookstore.entity.Book;
import com.ebookstore.entity.CartItem;
import com.ebookstore.entity.User;
import com.ebookstore.exception.BadRequestException;
import com.ebookstore.exception.ResourceNotFoundException;
import com.ebookstore.repository.BookRepository;
import com.ebookstore.repository.CartItemRepository;
import com.ebookstore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public CartSummaryDTO getCart(Long userId) {
        List<CartItem> items = cartItemRepository.findByUserIdOrderByAddedAtDesc(userId);

        List<CartItemDTO> itemDTOs = items.stream().map(item -> {
            BigDecimal total = item.getBook().getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            return CartItemDTO.builder()
                    .id(item.getId())
                    .bookId(item.getBook().getId())
                    .title(item.getBook().getTitle())
                    .author(item.getBook().getAuthor())
                    .isbn(item.getBook().getIsbn())
                    .unitPrice(item.getBook().getPrice())
                    .quantity(item.getQuantity())
                    .totalPrice(total)
                    .coverImageUrl(item.getBook().getCoverImageUrl())
                    .deliveryEstimateDays(item.getBook().getDeliveryEstimateDays())
                    .build();
        }).collect(Collectors.toList());

        BigDecimal subtotal = itemDTOs.stream()
                .map(CartItemDTO::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 8% estimated tax
        BigDecimal tax = subtotal.multiply(BigDecimal.valueOf(0.08)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal shipping = subtotal.compareTo(BigDecimal.valueOf(50)) >= 0 || subtotal.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(4.99);

        BigDecimal grandTotal = subtotal.add(tax).add(shipping);
        int totalItems = itemDTOs.stream().mapToInt(CartItemDTO::getQuantity).sum();

        return CartSummaryDTO.builder()
                .items(itemDTOs)
                .itemCount(totalItems)
                .subtotal(subtotal)
                .estimatedTax(tax)
                .shippingFee(shipping)
                .estimatedTotal(grandTotal)
                .build();
    }

    @Transactional
    public CartSummaryDTO addToCart(Long userId, AddToCartRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        Book book = bookRepository.findById(req.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + req.getBookId()));

        if (book.getStockQuantity() < req.getQuantity()) {
            throw new BadRequestException("Requested quantity (" + req.getQuantity() + ") exceeds available stock (" + book.getStockQuantity() + ")");
        }

        Optional<CartItem> existing = cartItemRepository.findByUserIdAndBookId(userId, req.getBookId());
        if (existing.isPresent()) {
            CartItem item = existing.get();
            item.setQuantity(item.getQuantity() + req.getQuantity());
            cartItemRepository.save(item);
        } else {
            CartItem newItem = CartItem.builder()
                    .user(user)
                    .book(book)
                    .quantity(req.getQuantity())
                    .build();
            cartItemRepository.save(newItem);
        }

        return getCart(userId);
    }

    @Transactional
    public CartSummaryDTO updateQuantity(Long userId, Long cartItemId, UpdateCartItemRequest req) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found: " + cartItemId));

        if (!item.getUser().getId().equals(userId)) {
            throw new BadRequestException("Unauthorized access to cart item");
        }

        if (req.getQuantity() <= 0) {
            cartItemRepository.delete(item);
        } else {
            if (item.getBook().getStockQuantity() < req.getQuantity()) {
                throw new BadRequestException("Stock insufficient for quantity: " + req.getQuantity());
            }
            item.setQuantity(req.getQuantity());
            cartItemRepository.save(item);
        }

        return getCart(userId);
    }

    @Transactional
    public CartSummaryDTO removeItem(Long userId, Long cartItemId) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found: " + cartItemId));

        if (!item.getUser().getId().equals(userId)) {
            throw new BadRequestException("Unauthorized access to cart item");
        }

        cartItemRepository.delete(item);
        return getCart(userId);
    }

    @Transactional
    public void clearCart(Long userId) {
        cartItemRepository.deleteByUserId(userId);
    }
}
