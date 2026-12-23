package com.shop.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne
    public User user;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_items")
    public List<OrderItem> items = new ArrayList<>();
    public BigDecimal total;
    public String address;
    public String paymentMethod;   // COD or PHONEPE
    public String paymentStatus;   // PENDING, PAID, REFUND_DUE
    public String status;          // PENDING_OTP, AWAITING_PAYMENT, PLACED, DELIVERED, CANCELLED
    @JsonIgnore
    public String otpHash;
    @JsonIgnore
    public LocalDateTime otpExpiry;
    @JsonIgnore
    public int otpAttempts;
    public LocalDateTime createdAt = LocalDateTime.now();
}
