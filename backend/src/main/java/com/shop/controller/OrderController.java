package com.shop.controller;

import com.shop.model.*;
import com.shop.repo.OrderRepository;
import com.shop.repo.ProductRepository;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    public record Item(Long productId, int quantity) {}
    public record NewOrder(List<Item> items, String address, String paymentMethod) {}
    public record Otp(String otp) {}

    private final OrderRepository orders;
    private final ProductRepository products;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final SecureRandom random = new SecureRandom();

    @Value("${app.demo}") private boolean demo;

    public OrderController(OrderRepository orders, ProductRepository products) {
        this.orders = orders;
        this.products = products;
    }

    @GetMapping
    public List<Order> mine(@RequestAttribute("user") User user) {
        return orders.findByUserOrderByIdDesc(user);
    }

    /** Step 1: create the order and send an OTP. Prices always come from the database. */
    @PostMapping
    public Map<String, Object> create(@RequestAttribute("user") User user, @RequestBody NewOrder req) {
        if (req.items() == null || req.items().isEmpty()) throw bad("Cart is empty");
        if (req.address() == null || req.address().isBlank()) throw bad("Enter delivery address");
        if (!"COD".equals(req.paymentMethod()) && !"PHONEPE".equals(req.paymentMethod())) {
            throw bad("Choose a payment method");
        }
        Order order = new Order();
        order.user = user;
        order.address = req.address().trim();
        order.paymentMethod = req.paymentMethod();
        order.paymentStatus = "PENDING";
        order.status = "PENDING_OTP";
        order.total = BigDecimal.ZERO;
        for (Item i : req.items()) {
            if (i.productId() == null || i.quantity() < 1 || i.quantity() > 50) throw bad("Invalid item");
            Product p = products.findById(i.productId()).orElseThrow(() -> bad("Product not found"));
            if (!p.available || !p.restaurant.active) throw bad(p.name + " is not available");
            OrderItem item = new OrderItem();
            item.productId = p.id;
            item.productName = p.name;
            item.price = p.price;
            item.quantity = i.quantity();
            order.items.add(item);
            order.total = order.total.add(p.price.multiply(BigDecimal.valueOf(i.quantity())));
        }
        String otp = String.format("%06d", random.nextInt(1_000_000));
        order.otpHash = encoder.encode(otp);
        order.otpExpiry = LocalDateTime.now().plusMinutes(5);
        orders.save(order);

        // Replace this line with an SMS or email service for real use
        System.out.println("OTP for order " + order.id + " (" + user.phone + "): " + otp);

        Map<String, Object> result = new HashMap<>();
        result.put("orderId", order.id);
        result.put("total", order.total);
        if (demo) result.put("demoOtp", otp);
        return result;
    }

    /** Step 2: the order succeeds only if the OTP matches. */
    @PostMapping("/{id}/verify")
    public Order verify(@RequestAttribute("user") User user, @PathVariable Long id, @RequestBody Otp req) {
        Order order = own(user, id);
        if (!"PENDING_OTP".equals(order.status)) throw bad("Order is already verified or closed");
        if (order.otpExpiry.isBefore(LocalDateTime.now()) || order.otpAttempts >= 3) {
            order.status = "CANCELLED";
            orders.save(order);
            throw bad("OTP expired. Please order again");
        }
        if (req.otp() == null || !encoder.matches(req.otp(), order.otpHash)) {
            order.otpAttempts++;
            orders.save(order);
            throw bad("Wrong OTP");
        }
        order.status = "COD".equals(order.paymentMethod) ? "PLACED" : "AWAITING_PAYMENT";
        return orders.save(order);
    }

    /** DEMO ONLY. A real app must confirm payment from PhonePe's server, never from the browser. */
    @PostMapping("/{id}/phonepe-demo")
    public Order demoPay(@RequestAttribute("user") User user, @PathVariable Long id) {
        if (!demo) throw bad("PhonePe is not configured");
        Order order = own(user, id);
        if (!"AWAITING_PAYMENT".equals(order.status)) throw bad("No payment is due");
        order.paymentStatus = "PAID";
        order.status = "PLACED";
        return orders.save(order);
    }

    private Order own(User user, Long id) {
        return orders.findById(id)
                .filter(o -> o.user.id.equals(user.id))
                .orElseThrow(() -> bad("Order not found"));
    }

    private ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
