package com.restaurant.model;

import com.restaurant.model.enums.MenuCategory;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Represents an item on the restaurant's menu.
 * Immutable identity (id, name, category) with mutable operational state (price, availability).
 */
@Getter
public class MenuItem {

    private final String id;
    private final String name;
    private final String description;
    private final MenuCategory category;

    // Mutable by Manager via UC-08
    private BigDecimal price;
    private boolean available;

    public MenuItem(String name, String description, MenuCategory category, BigDecimal price) {
        this.id = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.name = name;
        this.description = description;
        this.category = category;
        this.price = price;
        this.available = true;
    }

    /** UC-08: Manager updates price */
    public void updatePrice(BigDecimal newPrice) {
        if (newPrice == null || newPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price must be non-negative.");
        }
        this.price = newPrice;
    }

    /** UC-08: Manager toggles availability */
    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {
        String status = available ? "Available" : "OUT OF STOCK";
        return String.format("[%s] %-25s | %-12s | $%-8.2f | %s",
                id, name, category, price, status);
    }
}
