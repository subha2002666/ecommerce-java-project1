package com.ecommerce.controller;

import com.ecommerce.config.SessionAuth;
import com.ecommerce.dto.LoginRequest;
import com.ecommerce.dto.RegisterRequest;
import com.ecommerce.entity.User;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final SessionAuth sessionAuth;
    private final UserRepository userRepository;

    public AuthController(AuthService authService, SessionAuth sessionAuth, UserRepository userRepository) {
        this.authService = authService;
        this.sessionAuth = sessionAuth;
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public Map<String, Object> login(@Valid @RequestBody LoginRequest request, HttpServletRequest servletRequest) {
        Map<String, Object> user = authService.login(request, request.getAccountType());
        HttpSession oldSession = servletRequest.getSession(false);
        if (oldSession != null) oldSession.invalidate();
        HttpSession session = servletRequest.getSession(true);
        session.setAttribute("userId", ((Number) user.get("id")).longValue());
        session.setAttribute("role", user.get("role"));
        session.setAttribute("email", user.get("email"));
        return user;
    }

    @GetMapping("/me")
    public Map<String, Object> me(HttpSession session) {
        return authService.getUserSummary(sessionAuth.requireUserId(session));
    }

    @PostMapping("/logout")
    public Map<String, String> logout(HttpSession session) {
        session.invalidate();
        return Map.of("message", "Signed out");
    }

    @PostMapping("/forgot-password")
    public Map<String, String> forgotPassword(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Email is required");
        authService.requestPasswordReset(email);
        return Map.of("message", "If an account exists for that email, a password reset link will be sent.");
    }

    @PostMapping("/reset-password")
    public Map<String, String> resetPassword(@RequestBody Map<String, String> body) {
        authService.resetPassword(body.get("token"), body.get("password"));
        return Map.of("message", "Password updated. You can now sign in.");
    }
}
