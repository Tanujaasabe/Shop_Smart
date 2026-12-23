package com.shop.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String name;
    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    public Category category;
    public BigDecimal price;
    public String imageUrl;
    public boolean available = true;
    @ManyToOne
    public Restaurant restaurant;
}
