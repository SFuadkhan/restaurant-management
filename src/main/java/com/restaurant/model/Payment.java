package com.restaurant.model;

import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Immutable record of a completed payment transaction.
 * Created by PaymentService after all validations pass.
 */
@Getter
public class Payment {

    public enum Method { CASH, CARD }

    private final String orderId;
    private final BigDecimal amountDue;
    private final BigDecimal amountTendered;
    private final BigDecimal change;
    private final Method method;
    private final LocalDateTime processedAt;

    public Payment(String orderId, BigDecimal amountDue,
                   BigDecimal amountTendered, Method method) {
        this.orderId = orderId;
        this.amountDue = amountDue;
        this.amountTendered = amountTendered;
        this.change = amountTendered.subtract(amountDue);
        this.method = method;
        this.processedAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return String.format(
                "%n  ✅ Payment Confirmed%n" +
                        "  Method    : %s%n" +
                        "  Amount Due: $%.2f%n" +
                        "  Tendered  : $%.2f%n" +
                        "  Change    : $%.2f%n" +
                        "  Processed : %s%n",
                method, amountDue, amountTendered, change,
                processedAt.toString().substring(0, 19)
        );
    }
}
