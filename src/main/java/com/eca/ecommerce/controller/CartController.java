package com.eca.ecommerce.controller;

import com.eca.ecommerce.dto.AddToCartRequest;
import com.eca.ecommerce.dto.UpdateCartItemRequest;
import com.eca.ecommerce.model.Cart;
import com.eca.ecommerce.service.CartService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/carts")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping
    public Cart createCart() {
        return cartService.createCart();
    }

    @GetMapping("/{cartId}")
    public Cart getCart(@PathVariable Long cartId) {
        return cartService.getCart(cartId);
    }

    @PostMapping("/{cartId}/items")
    public Cart addItem(@PathVariable Long cartId, @Valid @RequestBody AddToCartRequest request) {
        return cartService.addItem(cartId, request);
    }

    @PutMapping("/{cartId}/items/{itemId}")
    public Cart updateItem(@PathVariable Long cartId,
                           @PathVariable Long itemId,
                           @Valid @RequestBody UpdateCartItemRequest request) {
        return cartService.updateItemQuantity(cartId, itemId, request);
    }

    @DeleteMapping("/{cartId}/items/{itemId}")
    public Cart removeItem(@PathVariable Long cartId, @PathVariable Long itemId) {
        return cartService.removeItem(cartId, itemId);
    }
}
