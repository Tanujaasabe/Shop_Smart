package com.shop.config;

import com.shop.model.User;
import com.shop.repo.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;

/** Checks the token on every protected request, so a blocked user is stopped at once. */
@Component
public class AuthInterceptor implements HandlerInterceptor {
    private final UserRepository users;

    public AuthInterceptor(UserRepository users) {
        this.users = users;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String token = request.getHeader("X-Token");
        User user = token == null ? null : users.findByToken(token).orElse(null);
        if (user == null || user.tokenExpiry.isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please login again");
        }
        if (user.blocked) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Your account is blocked");
        }
        String needed = request.getRequestURI().startsWith("/api/admin") ? "ADMIN" : "USER";
        if (!needed.equals(user.role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not allowed");
        }
        request.setAttribute("user", user);
        return true;
    }
}
