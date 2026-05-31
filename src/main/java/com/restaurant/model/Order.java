package com.restaurant.model;

import com.restaurant.model.enums.OrderStatus;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Core aggregate representing a table's order.
 * Enforces state machine rules: only PENDING orders can be modified or cancelled.
 */
@Getter
public class Order {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.08"); // 8% tax
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String orderId;
    private final int tableNumber;
    private final LocalDateTime createdAt;
    private final List<OrderItem> items;

    private OrderStatus status;
    private Payment payment;

    public Order(int tableNumber) {
        this.orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        this.tableNumber = tableNumber;
        this.createdAt = LocalDateTime.now();
        this.items = new ArrayList<>();
        this.status = OrderStatus.PENDING;
    }

    // ─── State Guards ────────────────────────────────────────────────

    public boolean isPending() {
        return this.status == OrderStatus.PENDING;
    }

    public boolean isReady() {
        return this.status == OrderStatus.READY;
    }

    // ─── Item Management (UC-02, UC-03) ─────────────────────────────

    /**
     * Adds a menu item to the order. If the item already exists, increments quantity.
     * Enforces PENDING state guard.
     */
    public void addItem(MenuItem menuItem, int quantity) {
        assertPending("add items to");
        if (!menuItem.isAvailable()) {
            throw new IllegalStateException("'" + menuItem.getName() + "' is currently out of stock.");
        }
        items.stream()
                .filter(oi -> oi.getMenuItem().getId().equals(menuItem.getId()))
                .findFirst()
                .ifPresentOrElse(
                        oi -> oi.incrementQuantity(quantity),
                        () -> items.add(new OrderItem(menuItem, quantity))
                );
    }

    /**
     * Removes a specific quantity of an item. Removes the line entirely if quantity reaches 0.
     */
    public void removeItem(String menuItemId, int quantity) {
        assertPending("remove items from");
        OrderItem target = items.stream()
                .filter(oi -> oi.getMenuItem().getId().equals(menuItemId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Item not found in this order."));

        if (target.getQuantity() <= quantity) {
            items.remove(target);
        } else {
            target.decrementQuantity(quantity);
        }
    }

    // ─── Financial Calculations ──────────────────────────────────────

    public BigDecimal getSubtotal() {
        return items.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTax() {
        return getSubtotal().multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getTotal() {
        return getSubtotal().add(getTax()).setScale(2, RoundingMode.HALF_UP);
    }

    // ─── State Transitions ───────────────────────────────────────────

    /** UC-06: Chef fulfills the order */
    public void markAsReady() {
        if (this.status != OrderStatus.PENDING) {
            throw new IllegalStateException(
                    "Only PENDING orders can be fulfilled. Current status: " + this.status);
        }
        if (items.isEmpty()) {
            throw new IllegalStateException("Cannot fulfill an empty order.");
        }
        this.status = OrderStatus.READY;
    }

    /** UC-04: Waiter cancels the order — only PENDING allowed (TC-4 guard) */
    public void cancel() {
        if (this.status != OrderStatus.PENDING) {
            throw new IllegalStateException(
                    "Cannot cancel an order with status: " + this.status +
                            ". Only PENDING orders may be cancelled.");
        }
        this.status = OrderStatus.CANCELLED;
        this.items.clear();
    }

    /** UC-07: Payment is attached after successful settlement */
    public void attachPayment(Payment payment) {
        if (this.status != OrderStatus.READY) {
            throw new IllegalStateException(
                    "Payment can only be processed for READY orders. Current status: " + this.status);
        }
        this.payment = payment;
        this.status = OrderStatus.PAID;
    }

    // ─── Utility ─────────────────────────────────────────────────────

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    private void assertPending(String action) {
        if (this.status != OrderStatus.PENDING) {
            throw new IllegalStateException(
                    "Cannot " + action + " a non-PENDING order. Current status: " + this.status);
        }
    }

    public String getSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%n┌─────────────────────────────────────────┐%n"));
        sb.append(String.format("│  Order ID : %-28s│%n", orderId));
        sb.append(String.format("│  Table    : %-28d│%n", tableNumber));
        sb.append(String.format("│  Status   : %-28s│%n", status));
        sb.append(String.format("│  Created  : %-28s│%n", createdAt.format(FORMATTER)));
        sb.append(String.format("├─────────────────────────────────────────┤%n"));
        sb.append(String.format("│  Items:%-34s│%n", ""));
        if (items.isEmpty()) {
            sb.append(String.format("│  %-39s│%n", "(no items)"));
        } else {
            items.forEach(i -> sb.append(String.format("│  %-39s│%n", i)));
        }
        sb.append(String.format("├─────────────────────────────────────────┤%n"));
        sb.append(String.format("│  Subtotal : $%-27.2f│%n", getSubtotal()));
        sb.append(String.format("│  Tax (8%%) : $%-27.2f│%n", getTax()));
        sb.append(String.format("│  TOTAL    : $%-27.2f│%n", getTotal()));
        sb.append(String.format("└─────────────────────────────────────────┘%n"));
        return sb.toString();
    }
}
