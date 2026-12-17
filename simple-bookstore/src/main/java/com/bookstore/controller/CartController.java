package com.bookstore.controller;

import com.bookstore.dto.CartDtos.AddItemRequest;
import com.bookstore.dto.CartDtos.CartResponse;
import com.bookstore.dto.CartDtos.UpdateItemRequest;
import com.bookstore.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carts")
@CrossOrigin
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    /** POST /api/carts */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CartResponse create() {
        return cartService.createCart();
    }

    /** GET /api/carts/{cartId} */
    @GetMapping("/{cartId}")
    public CartResponse get(@PathVariable Long cartId) {
        return cartService.getCart(cartId);
    }

    /** POST /api/carts/{cartId}/items */
    @PostMapping("/{cartId}/items")
    public CartResponse addItem(@PathVariable Long cartId, @Valid @RequestBody AddItemRequest req) {
        return cartService.addItem(cartId, req);
    }

    /** PUT /api/carts/{cartId}/items/{cartItemId} */
    @PutMapping("/{cartId}/items/{cartItemId}")
    public CartResponse updateItem(@PathVariable Long cartId, @PathVariable Long cartItemId,
                                   @Valid @RequestBody UpdateItemRequest req) {
        return cartService.updateItem(cartId, cartItemId, req);
    }

    /** DELETE /api/carts/{cartId}/items/{cartItemId} */
    @DeleteMapping("/{cartId}/items/{cartItemId}")
    public CartResponse removeItem(@PathVariable Long cartId, @PathVariable Long cartItemId) {
        return cartService.removeItem(cartId, cartItemId);
    }
}
