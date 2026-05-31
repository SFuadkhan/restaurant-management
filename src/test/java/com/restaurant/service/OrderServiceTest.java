package com.restaurant.service;

import com.restaurant.model.MenuItem;
import com.restaurant.model.Order;
import com.restaurant.model.enums.MenuCategory;
import com.restaurant.model.enums.OrderStatus;
import com.restaurant.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class OrderServiceTest {

    private OrderService orderService;
    private MenuItem testItem;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(new OrderRepository());
        testItem = new MenuItem("Test Burger", "A test item",
                MenuCategory.MAIN_COURSE, new BigDecimal("10.00"));
    }

    // ─── TC-1: Boundary — Minimum Order Value ────────────────────────

    @Test
    @DisplayName("TC-1 | Boundary: Order with exactly 1 item, quantity 1 initializes correctly")
    void tc1_minimumOrder_oneItemQuantityOne() {
        Order order = orderService.placeOrder(1);
        orderService.addItemToOrder(order.getOrderId(), testItem, 1);

        Order result = orderService.findById(order.getOrderId());

        assertAll("Minimum order assertions",
                () -> assertEquals(1, result.getItems().size(), "Should have exactly 1 line item"),
                () -> assertEquals(1, result.getItems().get(0).getQuantity(), "Quantity should be 1"),
                () -> assertEquals(OrderStatus.PENDING, result.getStatus(), "Status should be PENDING"),
                () -> assertEquals(new BigDecimal("10.00"), result.getSubtotal(), "Subtotal should be $10.00")
        );
    }

    // ─── TC-4: Negative — State Violation (Cancel READY order) ───────

    @Test
    @DisplayName("TC-4 | Negative: Cannot cancel an order that a Chef has marked READY")
    void tc4_stateViolation_cannotCancelReadyOrder() {
        Order order = orderService.placeOrder(2);
        orderService.addItemToOrder(order.getOrderId(), testItem, 1);
        orderService.fulfillOrder(order.getOrderId()); // Chef marks READY

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> orderService.cancelOrder(order.getOrderId()),
                "Should throw IllegalStateException when cancelling a READY order"
        );

        assertTrue(ex.getMessage().contains("READY"),
                "Exception message should mention READY status");
    }

    @Test
    @DisplayName("UC-02: Placing duplicate order on same table with PENDING order is blocked")
    void duplicateOrderOnSameTable_throws() {
        orderService.placeOrder(3);
        assertThrows(IllegalStateException.class, () -> orderService.placeOrder(3));
    }

    @Test
    @DisplayName("UC-03: Removing an item that reduces quantity to zero removes the line entirely")
    void removeItem_reducesToZero_removesLine() {
        Order order = orderService.placeOrder(4);
        orderService.addItemToOrder(order.getOrderId(), testItem, 2);
        orderService.removeItemFromOrder(order.getOrderId(), testItem.getId(), 2);

        assertTrue(orderService.findById(order.getOrderId()).getItems().isEmpty());
    }

    @Test
    @DisplayName("UC-06: Fulfilling an order transitions status to READY")
    void fulfillOrder_setsStatusToReady() {
        Order order = orderService.placeOrder(5);
        orderService.addItemToOrder(order.getOrderId(), testItem, 1);
        orderService.fulfillOrder(order.getOrderId());

        assertEquals(OrderStatus.READY, orderService.findById(order.getOrderId()).getStatus());
    }
}
