package com.shop.repo;

import com.shop.model.Order;
import com.shop.model.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserOrderByIdDesc(User user);
    List<Order> findAllByOrderByIdDesc();
}
