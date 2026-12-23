package com.shop.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "ads")
public class Ad {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String title;
    public String message;
    public String festival;
    public String imageUrl;
    public LocalDate startDate;
    public LocalDate endDate;
    public boolean active = true;
}
