package com.restaurant.model.enums;

/**
 * Represents the full lifecycle of a restaurant order.
 * State transitions: PENDING -> READY -> PAID
 * CANCELLED is a terminal state reachable only from PENDING.
 */
public enum OrderStatus {
    PENDING,    // Order placed, awaiting kitchen fulfillment
    READY,      // Chef has fulfilled the order
    PAID,       // Payment has been settled
    CANCELLED   // Order was voided before fulfillment
}
