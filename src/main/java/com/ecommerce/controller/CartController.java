package com.ecommerce.controller;

import com.ecommerce.config.SessionAuth;
import com.ecommerce.entity.CartItem;
import com.ecommerce.service.CartService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    private final CartService cartService;
    private final SessionAuth sessionAuth;

    public CartController(CartService cartService, SessionAuth sessionAuth) {
        this.cartService = cartService;
        this.sessionAuth = sessionAuth;
    }

    @GetMapping("/{userId}")
    public List<CartItem> getCart(@PathVariable Long userId, HttpSession session) {
        sessionAuth.requireOwnAccount(session, userId);
        return cartService.getCart(userId);
    }

    @PostMapping("/{userId}/add")
    public CartItem add(@PathVariable Long userId, @RequestBody Map<String, Integer> body, HttpSession session) {
        sessionAuth.requireOwnAccount(session, userId);
        Integer productId = body.get("productId");
        if (productId == null) throw new IllegalArgumentException("Product is required");
        return cartService.add(userId, productId.longValue(), body.getOrDefault("quantity", 1));
    }

    @PutMapping("/item/{itemId}")
    public CartItem update(@PathVariable Long itemId, @RequestBody Map<String, Integer> body, HttpSession session) {
        sessionAuth.requireUserId(session);
        Integer quantity = body.get("quantity");
        if (quantity == null) throw new IllegalArgumentException("Quantity is required");
        return cartService.update(itemId, quantity);
    }

    @DeleteMapping("/item/{itemId}")
    public void remove(@PathVariable Long itemId, HttpSession session) {
        sessionAuth.requireUserId(session);
        cartService.remove(itemId);
    }
}
