package com.ecommerce.controller;

import com.ecommerce.config.SessionAuth;
import com.ecommerce.entity.Order;
import com.ecommerce.entity.OrderItem;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.User;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final SessionAuth sessionAuth;
    private final AuthService authService;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public AdminController(SessionAuth sessionAuth, AuthService authService, UserRepository userRepository,
                           ProductRepository productRepository, OrderRepository orderRepository) {
        this.sessionAuth = sessionAuth;
        this.authService = authService;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @PostMapping("/sellers")
    public Map<String, String> grantSellerAdmin(@RequestBody Map<String, String> body, HttpSession session) {
        sessionAuth.requireRole(session, "HEAD_ADMIN");
        String email = body.get("email");
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Seller email is required");
        authService.grantSellerAdmin(email);
        return Map.of("message", "Seller admin access granted. They can now sign in using Seller / Admin login.");
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            HttpSession session) {
        sessionAuth.requireRole(session, "HEAD_ADMIN");
        LocalDate reportDate = date == null ? LocalDate.now() : date;
        LocalDateTime start = reportDate.atStartOfDay();
        LocalDateTime end = reportDate.plusDays(1).atStartOfDay();
        List<Order> dailyOrders = orderRepository
                .findByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtDesc(start, end);

        List<Map<String, Object>> sellers = userRepository.findByRole("ADMIN").stream().map(seller -> {
            Map<String, Object> summary = new LinkedHashMap<>();
            summary.put("id", seller.getId());
            summary.put("name", seller.getName());
            summary.put("email", seller.getEmail());
            summary.put("productCount", productRepository.countBySellerId(seller.getId()));
            return summary;
        }).toList();

        List<Map<String, Object>> orderSummaries = dailyOrders.stream().map(this::orderSummary).toList();
        Map<String, Object> dashboard = new LinkedHashMap<>();
        dashboard.put("date", reportDate.toString());
        dashboard.put("customerCount", userRepository.countByRole("CUSTOMER"));
        dashboard.put("sellerCount", sellers.size());
        dashboard.put("productCount", productRepository.count());
        dashboard.put("orderCount", orderRepository.count());
        dashboard.put("todayOrderCount", dailyOrders.size());
        dashboard.put("totalRevenue", orderRepository.sumTotalAmount());
        dashboard.put("todayRevenue", orderRepository.sumTotalAmountBetween(start, end));
        dashboard.put("sellers", sellers);
        dashboard.put("todayOrders", orderSummaries);
        return dashboard;
    }

    private Map<String, Object> orderSummary(Order order) {
        Map<String, Object> summary = new LinkedHashMap<>();
        User customer = order.getUser();
        summary.put("id", order.getId());
        summary.put("createdAt", order.getCreatedAt());
        summary.put("status", order.getStatus());
        summary.put("totalAmount", order.getTotalAmount());
        summary.put("customerName", customer.getName());
        summary.put("customerEmail", customer.getEmail());
        List<Map<String, Object>> items = new ArrayList<>();
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            User seller = product.getSeller();
            Map<String, Object> line = new LinkedHashMap<>();
            line.put("product", product.getName());
            line.put("quantity", item.getQuantity());
            line.put("price", item.getPrice());
            line.put("sellerName", seller == null ? "ShopSphere" : seller.getName());
            line.put("sellerEmail", seller == null ? "" : seller.getEmail());
            items.add(line);
        }
        summary.put("items", items);
        return summary;
    }
}
