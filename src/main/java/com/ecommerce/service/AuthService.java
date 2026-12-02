package com.ecommerce.service;

import com.ecommerce.dto.LoginRequest;
import com.ecommerce.dto.RegisterRequest;
import com.ecommerce.entity.PasswordResetToken;
import com.ecommerce.entity.User;
import com.ecommerce.repository.PasswordResetTokenRepository;
import com.ecommerce.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int RESET_TOKEN_BYTES = 32;

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository resetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    private final String appBaseUrl;
    private final String mailFrom;

    public AuthService(UserRepository userRepository,
                       PasswordResetTokenRepository resetTokenRepository,
                       PasswordEncoder passwordEncoder,
                       JavaMailSender mailSender,
                       org.springframework.core.env.Environment environment) {
        this.userRepository = userRepository;
        this.resetTokenRepository = resetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
        this.appBaseUrl = environment.getProperty("app.base-url", "http://localhost:8080").replaceAll("/$", "");
        this.mailFrom = environment.getProperty("app.mail.from", "");
    }

    public Map<String, Object> register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }

        User user = new User(request.getName(), request.getEmail(),
                passwordEncoder.encode(request.getPassword()), "CUSTOMER");
        userRepository.save(user);

        return Map.of("id", user.getId(), "name", user.getName(),
                "email", user.getEmail(), "role", user.getRole());
    }

    public Map<String, Object> login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        return Map.of("id", user.getId(), "name", user.getName(),
                "email", user.getEmail(), "role", user.getRole());
    }

    @Transactional
    public void requestPasswordReset(String email) {
        userRepository.findByEmail(email.trim()).ifPresent(user -> {
            resetTokenRepository.deleteByUserId(user.getId());
            byte[] randomBytes = new byte[RESET_TOKEN_BYTES];
            SECURE_RANDOM.nextBytes(randomBytes);
            String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
            resetTokenRepository.save(new PasswordResetToken(hashToken(rawToken), user,
                    LocalDateTime.now().plusMinutes(30)));

            SimpleMailMessage message = new SimpleMailMessage();
            if (!mailFrom.isBlank()) message.setFrom(mailFrom);
            message.setTo(user.getEmail());
            message.setSubject("Reset your ShopSphere password");
            message.setText("Use this link within 30 minutes to reset your password:\n\n"
                    + appBaseUrl + "/forgot-password.html?token=" + rawToken
                    + "\n\nIf you did not request this, you can ignore this email.");
            try {
                mailSender.send(message);
            } catch (MailException ex) {
                // Keep the response generic to avoid revealing whether an email is registered.
                log.warn("Could not send password reset email; verify SMTP configuration.", ex);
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
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is unavailable", ex);
        }
    }
}
