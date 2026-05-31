package com.restaurant.service;

import com.restaurant.model.Order;
import com.restaurant.model.Payment;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Handles UC-07: Payment Settlement.
 * Validates funds, calculates change, and attaches a Payment record to the Order.
 */
@Service
public class PaymentService {

    private final OrderService orderService;

    public PaymentService(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * UC-07: Process payment for a READY order.
     *
     * @param orderId       Target order ID
     * @param amountTendered Cash or card amount provided by customer
     * @param method        CASH or CARD
     * @return Completed Payment record
     * @throws IllegalStateException    if order is not READY
     * @throws IllegalArgumentException if tendered amount is insufficient (TC-3)
     */
    public Payment processPayment(String orderId, BigDecimal amountTendered, Payment.Method method) {
        Order order = orderService.findById(orderId);

        if (!order.isReady()) {
            throw new IllegalStateException(
                    "Cannot process payment. Order status is: " + order.getStatus() +
                            ". Order must be READY first.");
        }

        BigDecimal totalDue = order.getTotal();

        // TC-3: Insufficient funds guard
        if (amountTendered.compareTo(totalDue) < 0) {
            throw new IllegalArgumentException(String.format(
                    "Insufficient payment. Amount due: $%.2f | Tendered: $%.2f | Short by: $%.2f",
                    totalDue, amountTendered, totalDue.subtract(amountTendered)));
        }

        Payment payment = new Payment(orderId, totalDue, amountTendered, method);
        order.attachPayment(payment);
        return payment;
    }
}
