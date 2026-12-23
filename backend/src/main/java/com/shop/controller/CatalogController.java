package com.shop.controller;

import com.shop.model.Ad;
import com.shop.model.Product;
import com.shop.repo.AdRepository;
import com.shop.repo.ProductRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/catalog")
public class CatalogController {
    private final ProductRepository products;
    private final AdRepository ads;

    public CatalogController(ProductRepository products, AdRepository ads) {
        this.products = products;
        this.ads = ads;
    }

    @GetMapping("/products")
    public List<Product> products() {
        return products.findAll().stream()
                .filter(p -> p.available && p.restaurant.active)
                .toList();
    }

    /** Only ads that are switched on and within their dates. */
    @GetMapping("/ads")
    public List<Ad> ads() {
        LocalDate today = LocalDate.now();
        return ads.findAll().stream()
                .filter(a -> a.active)
                .filter(a -> a.startDate == null || !today.isBefore(a.startDate))
                .filter(a -> a.endDate == null || !today.isAfter(a.endDate))
                .toList();
    }
}
