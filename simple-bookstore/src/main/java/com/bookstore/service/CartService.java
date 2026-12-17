package com.bookstore.service;

import com.bookstore.dto.CartDtos.AddItemRequest;
import com.bookstore.dto.CartDtos.CartResponse;
import com.bookstore.dto.CartDtos.UpdateItemRequest;
import com.bookstore.entity.Cart;
import com.bookstore.entity.CartItem;
import com.bookstore.entity.Product;
import com.bookstore.exception.ConflictException;
import com.bookstore.exception.NotFoundException;
import com.bookstore.repository.CartRepository;
import com.bookstore.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository, ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }

    public CartResponse createCart() {
        return CartResponse.from(cartRepository.save(new Cart()));
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(Long cartId) {
        return CartResponse.from(findCart(cartId));
    }

    public CartResponse addItem(Long cartId, AddItemRequest req) {
        Cart cart = findActiveCart(cartId);
        Product product = productRepository.findById(req.productId())
                .orElseThrow(() -> new NotFoundException("Product not found: " + req.productId()));

        // If the book is already in the cart, raise its quantity instead of adding a second line.
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProduct().getProductId().equals(product.getProductId()))
                .findFirst()
                .orElse(null);

        int newQuantity = (item == null ? 0 : item.getQuantity()) + req.quantity();
        checkStock(product, newQuantity);

        if (item == null) {
            item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setUnitPrice(product.getPrice());
            cart.getItems().add(item);
        }
        item.setQuantity(newQuantity);

        return CartResponse.from(cartRepository.save(cart));
    }

    public CartResponse updateItem(Long cartId, Long cartItemId, UpdateItemRequest req) {
        Cart cart = findActiveCart(cartId);
        CartItem item = findItem(cart, cartItemId);
        checkStock(item.getProduct(), req.quantity());
        item.setQuantity(req.quantity());
        return CartResponse.from(cartRepository.save(cart));
    }

    public CartResponse removeItem(Long cartId, Long cartItemId) {
        Cart cart = findActiveCart(cartId);
        CartItem item = findItem(cart, cartItemId);
        cart.getItems().remove(item); // orphanRemoval deletes the row
        return CartResponse.from(cartRepository.save(cart));
    }

    // ---- helpers ----

    private Cart findCart(Long cartId) {
        return cartRepository.findById(cartId)
                .orElseThrow(() -> new NotFoundException("Cart not found: " + cartId));
    }

    private Cart findActiveCart(Long cartId) {
        Cart cart = findCart(cartId);
        if (!"ACTIVE".equals(cart.getStatus())) {
            throw new ConflictException("Cart " + cartId + " is already checked out");
        }
        return cart;
    }

    private CartItem findItem(Cart cart, Long cartItemId) {
        return cart.getItems().stream()
                .filter(i -> i.getCartItemId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Cart item not found: " + cartItemId));
    }

    private void checkStock(Product product, int wanted) {
        if (wanted > product.getStockQuantity()) {
            throw new ConflictException("Not enough stock for '" + product.getTitle()
                    + "'. Available: " + product.getStockQuantity());
        }
    }
}
