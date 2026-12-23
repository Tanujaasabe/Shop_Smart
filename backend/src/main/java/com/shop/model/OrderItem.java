package com.shop.model;

import jakarta.persistence.Embeddable;
import java.math.BigDecimal;

/** Name and price are copied at order time, so later price changes do not alter history. */
@Embeddable
public class OrderItem {
    public Long productId;
    public String productName;
    public BigDecimal price;
    public int quantity;
}
