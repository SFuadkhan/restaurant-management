package com.restaurant.model;

import lombok.Getter;

import java.math.BigDecimal;

/**
 * A line item within an order, linking a MenuItem with a requested quantity.
 * Quantity is mutable to support UC-03 (Modify Order).
 */
@Getter
public class OrderItem {

    private final MenuItem menuItem;
    private int quantity;

    public OrderItem(MenuItem menuItem, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
        this.menuItem = menuItem;
        this.quantity = quantity;
    }

    public void incrementQuantity(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Increment must be positive.");
        this.quantity += amount;
    }

    public void decrementQuantity(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Decrement must be positive.");
        if (this.quantity - amount < 0) throw new IllegalStateException("Cannot reduce quantity below zero.");
        this.quantity -= amount;
    }

    /** Subtotal for this line item */
    public BigDecimal getSubtotal() {
        return menuItem.getPrice().multiply(BigDecimal.valueOf(quantity));
    }

    @Override
    public String toString() {
        return String.format("  %-25s x%-3d @ $%-7.2f = $%.2f",
                menuItem.getName(), quantity, menuItem.getPrice(), getSubtotal());
    }
}
