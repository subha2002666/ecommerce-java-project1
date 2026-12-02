package com.ecommerce.config;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;

@Component
public class SessionAuth {
    public Long requireUserId(HttpSession session) {
        Object id = session.getAttribute("userId");
        if (!(id instanceof Long userId)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please sign in first");
        }
        return userId;
    }

    public String requireRole(HttpSession session, String... allowedRoles) {
        requireUserId(session);
        Object role = session.getAttribute("role");
        if (!(role instanceof String userRole) || Arrays.stream(allowedRoles).noneMatch(userRole::equals)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to do that");
        }
        return userRole;
    }

    public void requireOwnAccount(HttpSession session, Long userId) {
        if (!requireUserId(session).equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only access your own account");
        }
    }
}
