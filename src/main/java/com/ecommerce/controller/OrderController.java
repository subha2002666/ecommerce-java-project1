package com.ecommerce.controller;

import com.ecommerce.config.SessionAuth;
import com.ecommerce.entity.Order;
import com.ecommerce.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;
    private final SessionAuth sessionAuth;

    public OrderController(OrderService orderService, SessionAuth sessionAuth) {
        this.orderService = orderService;
        this.sessionAuth = sessionAuth;
    }

    @PostMapping("/checkout/{userId}")
    public Order checkout(@PathVariable Long userId, HttpSession session) {
        sessionAuth.requireOwnAccount(session, userId);
        return orderService.checkout(userId);
    }

    @GetMapping("/user/{userId}")
    public List<Order> userOrders(@PathVariable Long userId, HttpSession session) {
        sessionAuth.requireOwnAccount(session, userId);
        return orderService.getUserOrders(userId);
    }

    @GetMapping
    public List<Order> allOrders(HttpSession session) {
        sessionAuth.requireRole(session, "ADMIN", "HEAD_ADMIN");
        return orderService.getAllOrders();
    }

    @PutMapping("/{id}/status")
    public Order updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body, HttpSession session) {
        sessionAuth.requireRole(session, "ADMIN", "HEAD_ADMIN");
        return orderService.updateStatus(id, body.get("status"));
    }
}
