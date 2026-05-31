package com.restaurant.service;

import com.restaurant.model.MenuItem;
import com.restaurant.model.Order;
import com.restaurant.model.Payment;
import com.restaurant.model.enums.MenuCategory;
import com.restaurant.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PaymentServiceTest {

    private OrderService orderService;
    private PaymentService paymentService;
    private MenuItem testItem;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(new OrderRepository());
        paymentService = new PaymentService(orderService);

        // $10.00 item; total with 8% tax = $10.80
        testItem = new MenuItem("Test Item", "For testing",
                MenuCategory.MAIN_COURSE, new BigDecimal("10.00"));
    }

    private Order buildReadyOrder(int tableNum) {
        Order order = orderService.placeOrder(tableNum);
        orderService.addItemToOrder(order.getOrderId(), testItem, 1);
        orderService.fulfillOrder(order.getOrderId());
        return orderService.findById(order.getOrderId());
    }

    // ─── TC-2: Boundary — Exact Payment Match ────────────────────────

    @Test
    @DisplayName("TC-2 | Boundary: Exact payment produces zero change")
    void tc2_exactPaymentMatch_zeroChange() {
        Order order = buildReadyOrder(10);
        BigDecimal exactTotal = order.getTotal(); // $10.80

        Payment payment = paymentService.processPayment(
                order.getOrderId(), exactTotal, Payment.Method.CASH);

        assertAll("Exact payment assertions",
                () -> assertEquals(0, payment.getChange().compareTo(BigDecimal.ZERO),
                        "Change should be exactly $0.00"),
                () -> assertEquals(0, payment.getAmountTendered().compareTo(exactTotal),
                        "Tendered should equal total"),
                () -> assertEquals(Payment.Method.CASH, payment.getMethod())
        );
    }

    // ─── TC-3: Negative — Insufficient Funds ─────────────────────────

    @Test
    @DisplayName("TC-3 | Negative: Payment below total is rejected with descriptive error")
    void tc3_insufficientFunds_throwsIllegalArgument() {
        Order order = buildReadyOrder(11);
        BigDecimal shortPayment = new BigDecimal("5.00"); // Total is $10.80

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> paymentService.processPayment(
                        order.getOrderId(), shortPayment, Payment.Method.CASH),
                "Should throw when tendered < total"
        );

        assertTrue(ex.getMessage().contains("Insufficient"),
                "Error message should indicate insufficient payment");
    }

    @Test
    @DisplayName("UC-07: Cannot pay for a non-READY order")
    void payment_onPendingOrder_throws() {
        Order order = orderService.placeOrder(12);
        orderService.addItemToOrder(order.getOrderId(), testItem, 1);
        // Order is PENDING, not READY

        assertThrows(IllegalStateException.class,
                () -> paymentService.processPayment(
                        order.getOrderId(), new BigDecimal("20.00"), Payment.Method.CARD));
    }

    @Test
    @DisplayName("UC-07: Card payment over total correctly calculates change")
    void cardPayment_overTotal_correctChange() {
        Order order = buildReadyOrder(13);
        BigDecimal tendered = new BigDecimal("20.00");
        BigDecimal expectedChange = tendered.subtract(order.getTotal());

        Payment payment = paymentService.processPayment(
                order.getOrderId(), tendered, Payment.Method.CARD);

        assertEquals(0, expectedChange.compareTo(payment.getChange()));
        assertEquals(Payment.Method.CARD, payment.getMethod());
    }
}
