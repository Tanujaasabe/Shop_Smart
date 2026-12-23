package com.shop.controller;

import com.shop.model.*;
import com.shop.repo.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final UserRepository users;
    private final RestaurantRepository restaurants;
    private final ProductRepository products;
    private final AdRepository ads;
    private final OrderRepository orders;

    public AdminController(UserRepository users, RestaurantRepository restaurants,
                           ProductRepository products, AdRepository ads, OrderRepository orders) {
        this.users = users;
        this.restaurants = restaurants;
        this.products = products;
        this.ads = ads;
        this.orders = orders;
    }

    @GetMapping("/orders")
    public List<Order> orders() {
        return orders.findAllByOrderByIdDesc();
    }

    @PutMapping("/orders/{id}/{status}")
    public Order orderStatus(@PathVariable Long id, @PathVariable String status) {
        Order o = orders.findById(id).orElseThrow(() -> bad("Order not found"));
        if (!"PLACED".equals(o.status)) throw bad("Only placed orders can be changed");
        if ("DELIVERED".equals(status)) {
            o.paymentStatus = "PAID";
        } else if ("CANCELLED".equals(status)) {
            if ("PAID".equals(o.paymentStatus)) o.paymentStatus = "REFUND_DUE";
        } else {
            throw bad("Invalid status");
        }
        o.status = status;
        return orders.save(o);
    }

    @GetMapping("/users")
    public List<User> users() {
        return users.findAll().stream().filter(u -> "USER".equals(u.role)).toList();
    }

    @PutMapping("/users/{id}/blocked/{blocked}")
    public User block(@PathVariable Long id, @PathVariable boolean blocked) {
        User u = users.findById(id).filter(x -> "USER".equals(x.role)).orElseThrow(() -> bad("User not found"));
        u.blocked = blocked;
        if (blocked) u.token = null;
        return users.save(u);
    }

    @GetMapping("/restaurants")
    public List<Restaurant> restaurants() {
        return restaurants.findAll();
    }

    /** Add (no id) or edit (with id). Set active=false to hide it. */
    @PostMapping("/restaurants")
    public Restaurant saveRestaurant(@RequestBody Restaurant r) {
        if (r.name == null || r.name.isBlank() || r.type == null || r.type.isBlank()) {
            throw bad("Name and type are required");
        }
        return restaurants.save(r);
    }

    @GetMapping("/products")
    public List<Product> products() {
        return products.findAll();
    }

    @PostMapping("/products")
    public Product saveProduct(@RequestBody Product p) {
        if (p.name == null || p.name.isBlank() || p.category == null
                || p.price == null || p.price.signum() <= 0
                || p.restaurant == null || p.restaurant.id == null) {
            throw bad("Name, category, price above 0 and restaurant are required");
        }
        p.restaurant = restaurants.findById(p.restaurant.id).orElseThrow(() -> bad("Restaurant not found"));
        return products.save(p);
    }

    @GetMapping("/ads")
    public List<Ad> ads() {
        return ads.findAll();
    }

    @PostMapping("/ads")
    public Ad saveAd(@RequestBody Ad ad) {
        if (ad.title == null || ad.title.isBlank()) throw bad("Title is required");
        return ads.save(ad);
    }

    @DeleteMapping("/ads/{id}")
    public void deleteAd(@PathVariable Long id) {
        ads.deleteById(id);
    }

    private ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
