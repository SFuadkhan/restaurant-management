package com.restaurant.service;

import com.restaurant.model.MenuItem;
import com.restaurant.model.Order;
import com.restaurant.model.enums.OrderStatus;
import com.restaurant.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Central business logic for UC-02 through UC-06.
 * Enforces all state machine transitions and business rules.
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /** UC-02: Place a new order for a table */
    public Order placeOrder(int tableNumber) {
        if (tableNumber <= 0) {
            throw new IllegalArgumentException("Table number must be positive.");
        }
        if (orderRepository.existsByTableAndStatus(tableNumber, OrderStatus.PENDING)) {
            throw new IllegalStateException(
                    "Table " + tableNumber + " already has an active PENDING order.");
        }
        Order order = new Order(tableNumber);
        orderRepository.save(order);
        return order;
    }

    /** UC-03: Add an item to an existing PENDING order */
    public Order addItemToOrder(String orderId, MenuItem menuItem, int quantity) {
        Order order = findOrThrow(orderId);
        order.addItem(menuItem, quantity);
        orderRepository.save(order);
        return order;
    }

    /** UC-03: Remove an item quantity from an existing PENDING order */
    public Order removeItemFromOrder(String orderId, String menuItemId, int quantity) {
        Order order = findOrThrow(orderId);
        order.removeItem(menuItemId, quantity);
        orderRepository.save(order);
        return order;
    }

    /** UC-04: Cancel a PENDING order — TC-4 guard enforced in Order.cancel() */
    public Order cancelOrder(String orderId) {
        Order order = findOrThrow(orderId);
        order.cancel(); // throws if not PENDING
        orderRepository.save(order);
        return order;
    }

    /** UC-05: View kitchen queue — all PENDING orders */
    public List<Order> getKitchenQueue() {
        return orderRepository.findByStatus(OrderStatus.PENDING);
    }

    /** UC-06: Chef fulfills an order */
    public Order fulfillOrder(String orderId) {
        Order order = findOrThrow(orderId);
        order.markAsReady();
        orderRepository.save(order);
        return order;
    }

    public Order findById(String orderId) {
        return findOrThrow(orderId);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    private Order findOrThrow(String orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new NoSuchElementException("Order not found: " + orderId));
    }
}
