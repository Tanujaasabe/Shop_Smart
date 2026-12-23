package com.shop.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Column(nullable = false)
    public String name;
    @Column(nullable = false, unique = true)
    public String email;
    public String phone;
    @JsonIgnore
    public String passwordHash;
    public String role = "USER";
    public boolean blocked;
    @JsonIgnore
    public String token;
    @JsonIgnore
    public LocalDateTime tokenExpiry;
}
