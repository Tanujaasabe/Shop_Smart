package com.shop.config;

import com.shop.model.*;
import com.shop.repo.*;
import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final RestaurantRepository restaurants;
    private final ProductRepository products;
    private final AdRepository ads;

    @Value("${app.admin.email}") private String adminEmail;
    @Value("${app.admin.password}") private String adminPassword;

    public DataSeeder(UserRepository users, RestaurantRepository restaurants,
                      ProductRepository products, AdRepository ads) {
        this.users = users;
        this.restaurants = restaurants;
        this.products = products;
        this.ads = ads;
    }

    @Override
    public void run(String... args) {
        if (users.findByEmail(adminEmail).isEmpty()) {
            User admin = new User();
            admin.name = "Admin";
            admin.email = adminEmail;
            admin.passwordHash = new BCryptPasswordEncoder().encode(adminPassword);
            admin.role = "ADMIN";
            users.save(admin);
        }
        if (restaurants.count() > 0) return;

        Restaurant food = restaurant("Spice Garden", "Veg Restaurant", "MG Road");
        Restaurant mart = restaurant("Daily Mart", "Grocery and General Store", "Station Road");

        add(food, Category.FOOD, "Paneer Butter Masala", 220);
        add(food, Category.FOOD, "Veg Biryani", 180);
        add(food, Category.CHOCOLATE_CAKE, "Chocolate Cake 500g", 350);
        add(food, Category.ICECREAM_COLDDRINK, "Vanilla Ice Cream", 90);
        add(mart, Category.ICECREAM_COLDDRINK, "Cold Drink 750ml", 45);
        add(mart, Category.GROCERY, "Basmati Rice 1kg", 140);
        add(mart, Category.GROCERY, "Sugar 1kg", 48);
        add(mart, Category.DAIRY, "Milk 1L", 62);
        add(mart, Category.DAIRY, "Curd 400g", 40);
        add(mart, Category.FRUITS_VEGETABLES, "Apple 1kg", 180);
        add(mart, Category.FRUITS_VEGETABLES, "Tomato 1kg", 40);
        add(mart, Category.GIFT, "Festival Gift Hamper", 799);
        add(mart, Category.CHOCOLATE_CAKE, "Chocolate Box", 250);
        add(mart, Category.CLOTHES, "Cotton T-Shirt", 399);
        add(mart, Category.CLOTHES, "Kurta", 699);

        Ad ad = new Ad();
        ad.title = "Christmas and New Year Offers";
        ad.message = "Cakes and gift hampers for your celebration";
        ad.festival = "Christmas";
        ads.save(ad);
    }

    private Restaurant restaurant(String name, String type, String address) {
        Restaurant r = new Restaurant();
        r.name = name;
        r.type = type;
        r.address = address;
        return restaurants.save(r);
    }

    private void add(Restaurant r, Category category, String name, int price) {
        Product p = new Product();
        p.restaurant = r;
        p.category = category;
        p.name = name;
        p.price = BigDecimal.valueOf(price);
        products.save(p);
    }
}
