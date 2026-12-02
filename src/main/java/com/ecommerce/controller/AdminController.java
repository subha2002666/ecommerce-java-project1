package com.ecommerce.controller;

import com.ecommerce.config.SessionAuth;
import com.ecommerce.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final SessionAuth sessionAuth;
    private final AuthService authService;

    public AdminController(SessionAuth sessionAuth, AuthService authService) {
        this.sessionAuth = sessionAuth;
        this.authService = authService;
    }

    @PostMapping("/sellers")
    public Map<String, String> grantSellerAdmin(@RequestBody Map<String, String> body, HttpSession session) {
        sessionAuth.requireRole(session, "HEAD_ADMIN");
        String email = body.get("email");
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Seller email is required");
        authService.grantSellerAdmin(email);
        return Map.of("message", "Seller admin access granted. They can now sign in using Admin login.");
    }
}
