package com.eca.ecommerce.service;

import com.eca.ecommerce.dto.AddToCartRequest;
import com.eca.ecommerce.dto.UpdateCartItemRequest;
import com.eca.ecommerce.model.Cart;
import com.eca.ecommerce.model.CartItem;
import com.eca.ecommerce.model.CartStatus;
import com.eca.ecommerce.model.Product;
import com.eca.ecommerce.repository.CartItemRepository;
import com.eca.ecommerce.repository.CartRepository;
import com.eca.ecommerce.repository.ProductRepository;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository,
                       CartItemRepository cartItemRepository,
                       ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

    public Cart createCart() {
        Cart cart = new Cart();
        cart.setStatus(CartStatus.ACTIVE);
        return cartRepository.save(cart);
    }

    public Cart getCart(Long cartId) {
        return cartRepository.findById(cartId)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found: " + cartId));
    }

    @Transactional
    public Cart addItem(Long cartId, AddToCartRequest request) {
        Cart cart = validateActiveCart(getCart(cartId));
        Product product = getProduct(request.getProductId());

        if (product.getStockQuantity() < request.getQuantity()) {
            throw new IllegalArgumentException("Insufficient stock for product: " + product.getName());
        }

        CartItem item = cart.getItems().stream()
                .filter(existing -> existing.getProduct().getId().equals(product.getId()))
                .findFirst()
                .orElse(null);

        if (item == null) {
            item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setUnitPrice(product.getPrice());
            item.setQuantity(request.getQuantity());
            item.setLineTotal(product.getPrice().multiply(BigDecimal.valueOf(request.getQuantity())));
            cart.getItems().add(item);
        } else {
            int newQty = item.getQuantity() + request.getQuantity();
            if (product.getStockQuantity() < newQty) {
                throw new IllegalArgumentException("Insufficient stock for requested quantity");
            }
            item.setQuantity(newQty);
            item.setLineTotal(item.getUnitPrice().multiply(BigDecimal.valueOf(newQty)));
        }

        recalculateCartTotal(cart);
        return cartRepository.save(cart);
    }

    @Transactional
    public Cart updateItemQuantity(Long cartId, Long itemId, UpdateCartItemRequest request) {
        Cart cart = validateActiveCart(getCart(cartId));

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found: " + itemId));

        if (item.getProduct().getStockQuantity() < request.getQuantity()) {
            throw new IllegalArgumentException("Insufficient stock for product: " + item.getProduct().getName());
        }

        item.setQuantity(request.getQuantity());
        item.setLineTotal(item.getUnitPrice().multiply(BigDecimal.valueOf(request.getQuantity())));
        recalculateCartTotal(cart);

        return cartRepository.save(cart);
    }

    @Transactional
    public Cart removeItem(Long cartId, Long itemId) {
        Cart cart = validateActiveCart(getCart(cartId));
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found: " + itemId));

        cart.getItems().remove(item);
        cartItemRepository.delete(item);
        recalculateCartTotal(cart);

        return cartRepository.save(cart);
    }

    @Transactional
    public Cart checkoutCart(Long cartId) {
        Cart cart = validateActiveCart(getCart(cartId));

        if (cart.getItems().isEmpty()) {
            throw new IllegalStateException("Cannot checkout an empty cart");
        }

        for (CartItem item : cart.getItems()) {
            Product product = item.getProduct();
            if (product.getStockQuantity() < item.getQuantity()) {
                throw new IllegalStateException("Insufficient stock during checkout for product: " + product.getName());
            }
            product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
            productRepository.save(product);
        }

        cart.setStatus(CartStatus.CHECKED_OUT);
        return cartRepository.save(cart);
    }

    private Product getProduct(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));
    }

    private Cart validateActiveCart(Cart cart) {
        if (cart.getStatus() != CartStatus.ACTIVE) {
            throw new IllegalStateException("Cart is already checked out");
        }
        return cart;
    }

    private void recalculateCartTotal(Cart cart) {
        BigDecimal total = cart.getItems().stream()
                .map(CartItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        cart.setTotalAmount(total);
    }
}
