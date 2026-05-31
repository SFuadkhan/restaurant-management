package com.restaurant.repository;

import com.restaurant.model.Order;
import com.restaurant.model.enums.OrderStatus;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Singleton in-memory store for all orders, keyed by orderId.
 * Chronological ordering is preserved via LinkedHashMap insertion order.
 */
@Repository
public class OrderRepository {

    private final Map<String, Order> store = new LinkedHashMap<>();

    public void save(Order order) {
        store.put(order.getOrderId(), order);
    }

    public Optional<Order> findById(String orderId) {
        return Optional.ofNullable(store.get(orderId));
    }

    public List<Order> findAll() {
        return new ArrayList<>(store.values());
    }

    /** UC-05: Kitchen queue — all PENDING orders, chronologically sorted */
    public List<Order> findByStatus(OrderStatus status) {
        return store.values().stream()
                .filter(o -> o.getStatus() == status)
                .collect(Collectors.toList());
    }

    public boolean existsByTableAndStatus(int tableNumber, OrderStatus status) {
        return store.values().stream()
                .anyMatch(o -> o.getTableNumber() == tableNumber && o.getStatus() == status);
    }
}
