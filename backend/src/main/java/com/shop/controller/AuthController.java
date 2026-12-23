package com.shop.controller;

import com.shop.model.User;
import com.shop.repo.UserRepository;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    public record Register(String name, String email, String phone, String password) {}
    public record Login(String email, String password) {}

    private final UserRepository users;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthController(UserRepository users) {
        this.users = users;
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Register req) {
        if (req.name() == null || req.name().isBlank()
                || req.email() == null || !req.email().contains("@")
                || req.phone() == null || !req.phone().matches("\\d{10}")
                || req.password() == null || req.password().length() < 6) {
            throw bad("Enter name, valid email, 10 digit phone and password of 6+ characters");
        }
        String email = req.email().trim().toLowerCase();
        if (users.findByEmail(email).isPresent()) throw bad("Email already registered");
        User u = new User();
        u.name = req.name().trim();
        u.email = email;
        u.phone = req.phone();
        u.passwordHash = encoder.encode(req.password());
        users.save(u);
        return session(u);
    }

    @PostMapping("/user/login")
    public Map<String, Object> userLogin(@RequestBody Login req) {
        return login(req, "USER");
    }

    @PostMapping("/admin/login")
    public Map<String, Object> adminLogin(@RequestBody Login req) {
        return login(req, "ADMIN");
    }

    private Map<String, Object> login(Login req, String role) {
        if (req.email() == null || req.password() == null) throw bad("Enter email and password");
        User u = users.findByEmail(req.email().trim().toLowerCase()).orElse(null);
        if (u == null || !u.role.equals(role) || !encoder.matches(req.password(), u.passwordHash)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong email or password");
        }
        if (u.blocked) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Your account is blocked");
        return session(u);
    }

    private Map<String, Object> session(User u) {
        u.token = UUID.randomUUID().toString();
        u.tokenExpiry = LocalDateTime.now().plusHours(12);
        users.save(u);
        return Map.of("token", u.token, "name", u.name, "role", u.role);
    }

    private ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
