package com.ecommerce.service;

import com.ecommerce.dto.LoginRequest;
import com.ecommerce.dto.RegisterRequest;
import com.ecommerce.entity.PasswordResetToken;
import com.ecommerce.entity.User;
import com.ecommerce.repository.PasswordResetTokenRepository;
import com.ecommerce.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Map;

@Service
public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository resetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    private final String headAdminEmail;
    private final String appBaseUrl;
    private final String mailFrom;

    public AuthService(UserRepository userRepository, PasswordResetTokenRepository resetTokenRepository,
                       PasswordEncoder passwordEncoder, JavaMailSender mailSender, Environment environment) {
        this.userRepository = userRepository;
        this.resetTokenRepository = resetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
        this.headAdminEmail = environment.getProperty("app.head-admin.email", "subhannamaji@gmail.com").trim();
        this.appBaseUrl = environment.getProperty("app.base-url", "http://localhost:8080").replaceAll("/$", "");
        this.mailFrom = environment.getProperty("app.mail.from", "");
    }

    public Map<String, Object> register(RegisterRequest request) {
        String email = request.getEmail().trim();
        if (email.equalsIgnoreCase(headAdminEmail)) {
            throw new IllegalArgumentException("The head-admin account is provisioned from server configuration; contact the site owner.");
        }
        if (userRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }
        User user = userRepository.save(new User(request.getName(), email,
                passwordEncoder.encode(request.getPassword()), "CUSTOMER"));
        return userSummary(user);
    }

    public Map<String, Object> login(LoginRequest request, String requestedRole) {
        User user = userRepository.findByEmail(request.getEmail().trim())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        String role = user.getRole();
        boolean adminLogin = "ADMIN".equalsIgnoreCase(requestedRole);
        if (adminLogin && !("ADMIN".equals(role) || "HEAD_ADMIN".equals(role))) {
            throw new IllegalArgumentException("This account is not an administrator account. Choose Customer or contact the head admin.");
        }
        if (!adminLogin && !"CUSTOMER".equals(role)) {
            throw new IllegalArgumentException("Choose Admin login for this account.");
        }
        return userSummary(user);
    }

    @Transactional
    public void grantSellerAdmin(String email) {
        User user = userRepository.findByEmail(email.trim())
                .orElseThrow(() -> new IllegalArgumentException("No registered customer found with that email"));
        if ("HEAD_ADMIN".equals(user.getRole())) {
            throw new IllegalArgumentException("The head-admin account cannot be changed here");
        }
        user.setRole("ADMIN");
        userRepository.save(user);
    }

    public Map<String, Object> getUserSummary(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Account no longer exists"));
        return userSummary(user);
    }

    private Map<String, Object> userSummary(User user) {
        return Map.of("id", user.getId(), "name", user.getName(),
                "email", user.getEmail(), "role", user.getRole());
    }

    @Transactional
    public void requestPasswordReset(String email) {
        userRepository.findByEmail(email.trim()).ifPresent(user -> {
            resetTokenRepository.deleteByUserId(user.getId());
            byte[] bytes = new byte[32];
            RANDOM.nextBytes(bytes);
            String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            resetTokenRepository.save(new PasswordResetToken(hashToken(rawToken), user, LocalDateTime.now().plusMinutes(30)));
            SimpleMailMessage message = new SimpleMailMessage();
            if (!mailFrom.isBlank()) message.setFrom(mailFrom);
            message.setTo(user.getEmail());
            message.setSubject("Reset your ShopSphere password");
            message.setText("Use this link within 30 minutes to reset your password:\n\n" + appBaseUrl
                    + "/forgot-password.html?token=" + rawToken + "\n\nIf you did not request this, ignore this email.");
            try {
                mailSender.send(message);
            } catch (MailException ex) {
                log.warn("Could not send password-reset email. Check SMTP configuration.", ex);
            }
        });
    }

    @Transactional
    public void resetPassword(String rawToken, String newPassword) {
        if (rawToken == null || rawToken.isBlank() || newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException("Provide a valid reset link and a password of at least 8 characters");
        }
        PasswordResetToken token = resetTokenRepository.findByTokenHash(hashToken(rawToken))
                .filter(reset -> reset.getExpiresAt().isAfter(LocalDateTime.now()))
                .orElseThrow(() -> new IllegalArgumentException("Reset link is invalid or expired"));
        User user = token.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        resetTokenRepository.deleteByUserId(user.getId());
    }

    private String hashToken(String token) {
        try {
            return java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 unavailable", ex);
        }
    }
}
