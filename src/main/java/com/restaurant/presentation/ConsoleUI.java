package com.restaurant.presentation;

import com.restaurant.model.MenuItem;
import com.restaurant.model.Order;
import com.restaurant.model.Payment;
import com.restaurant.model.enums.OrderStatus;
import com.restaurant.service.MenuService;
import com.restaurant.service.OrderService;
import com.restaurant.service.PaymentService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Presentation Layer: Decoupled Console UI implementing CommandLineRunner.
 * Routes user input to the appropriate service. All business logic stays in services.
 */
@Component
public class ConsoleUI implements CommandLineRunner {

    private final MenuService menuService;
    private final OrderService orderService;
    private final PaymentService paymentService;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleUI(MenuService menuService,
                     OrderService orderService,
                     PaymentService paymentService) {
        this.menuService = menuService;
        this.orderService = orderService;
        this.paymentService = paymentService;
    }

    @Override
    public void run(String... args) {
        printBanner();
        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1"  -> viewMenu();
                case "2"  -> placeOrder();
                case "3"  -> modifyOrder();
                case "4"  -> cancelOrder();
                case "5"  -> viewKitchenQueue();
                case "6"  -> fulfillOrder();
                case "7"  -> processPayment();
                case "8"  -> manageMenuCatalog();
                case "9"  -> viewAllOrders();
                case "0"  -> { running = false; printGoodbye(); }
                default   -> System.out.println("  ⚠ Invalid option. Please try again.");
            }
        }
    }

    // ─── UC-01: View Menu ────────────────────────────────────────────

    private void viewMenu() {
        System.out.println("\n═══════════════ 🍽  ACTIVE MENU ═══════════════");
        List<MenuItem> items = menuService.getActiveMenu();
        if (items.isEmpty()) {
            System.out.println("  No items currently available.");
        } else {
            items.forEach(item -> System.out.println("  " + item));
        }
        System.out.println("════════════════════════════════════════════════\n");
    }

    // ─── UC-02: Place New Order ──────────────────────────────────────

    private void placeOrder() {
        System.out.println("\n─── Place New Order ───");
        int tableNumber = promptInt("Enter table number: ");
        try {
            Order order = orderService.placeOrder(tableNumber);
            System.out.println("  ✅ Order created: " + order.getOrderId() +
                    " for Table " + tableNumber);

            // Immediately allow adding items
            addItemsLoop(order);
        } catch (Exception e) {
            printError(e);
        }
    }

    private void addItemsLoop(Order order) {
        String cont = "y";
        while (cont.equalsIgnoreCase("y")) {
            viewMenu();
            String itemId = promptString("Enter Menu Item ID to add (or SKIP): ");
            if (itemId.equalsIgnoreCase("SKIP")) break;
            int qty = promptInt("Quantity: ");
            try {
                MenuItem item = menuService.findById(itemId);
                orderService.addItemToOrder(order.getOrderId(), item, qty);
                System.out.println("  ✅ Added: " + item.getName() + " x" + qty);
            } catch (Exception e) {
                printError(e);
            }
            cont = promptString("Add another item? (y/n): ");
        }
        System.out.println(order.getSummary());
    }

    // ─── UC-03: Modify Pending Order ─────────────────────────────────

    private void modifyOrder() {
        System.out.println("\n─── Modify Pending Order ───");
        String orderId = promptString("Enter Order ID: ");
        try {
            Order order = orderService.findById(orderId);
            System.out.println(order.getSummary());

            System.out.println("  1. Add item\n  2. Remove item");
            String action = promptString("Select action: ");

            if (action.equals("1")) {
                viewMenu();
                String itemId = promptString("Enter Menu Item ID: ");
                int qty = promptInt("Quantity to add: ");
                MenuItem item = menuService.findById(itemId);
                orderService.addItemToOrder(orderId, item, qty);
                System.out.println("  ✅ Item added.");
            } else if (action.equals("2")) {
                String itemId = promptString("Enter Menu Item ID to remove: ");
                int qty = promptInt("Quantity to remove: ");
                orderService.removeItemFromOrder(orderId, itemId, qty);
                System.out.println("  ✅ Item removed.");
            }
            System.out.println(orderService.findById(orderId).getSummary());
        } catch (Exception e) {
            printError(e);
        }
    }

    // ─── UC-04: Cancel Order ─────────────────────────────────────────

    private void cancelOrder() {
        System.out.println("\n─── Cancel Order ───");
        String orderId = promptString("Enter Order ID to cancel: ");
        try {
            Order cancelled = orderService.cancelOrder(orderId);
            System.out.println("  ✅ Order " + cancelled.getOrderId() + " has been CANCELLED.");
        } catch (Exception e) {
            printError(e);
        }
    }

    // ─── UC-05: View Kitchen Queue ───────────────────────────────────

    private void viewKitchenQueue() {
        System.out.println("\n═══════════════ 👨‍🍳  KITCHEN QUEUE ═══════════════");
        List<Order> queue = orderService.getKitchenQueue();
        if (queue.isEmpty()) {
            System.out.println("  No pending orders in the kitchen queue.");
        } else {
            queue.forEach(o -> {
                System.out.printf("  [%s] Table %-3d | Items: %-2d | Total: $%.2f%n",
                        o.getOrderId(), o.getTableNumber(),
                        o.getItems().size(), o.getTotal());
            });
        }
        System.out.println("═══════════════════════════════════════════════════\n");
    }

    // ─── UC-06: Fulfill Order ────────────────────────────────────────

    private void fulfillOrder() {
        System.out.println("\n─── Fulfill Order (Chef) ───");
        String orderId = promptString("Enter Order ID to mark READY: ");
        try {
            Order order = orderService.fulfillOrder(orderId);
            System.out.println("  ✅ Order " + order.getOrderId() +
                    " is now READY for Table " + order.getTableNumber() + ".");
        } catch (Exception e) {
            printError(e);
        }
    }

    // ─── UC-07: Process Payment ──────────────────────────────────────

    private void processPayment() {
        System.out.println("\n─── Process Payment ───");
        String orderId = promptString("Enter Order ID: ");
        try {
            Order order = orderService.findById(orderId);
            System.out.println(order.getSummary());

            System.out.println("  Payment Method:  1. CASH   2. CARD");
            String methodChoice = promptString("Select method: ");
            Payment.Method method = methodChoice.equals("2") ? Payment.Method.CARD : Payment.Method.CASH;

            BigDecimal tendered = promptDecimal("Enter amount tendered: $");
            Payment payment = paymentService.processPayment(orderId, tendered, method);
            System.out.println(payment);
        } catch (Exception e) {
            printError(e);
        }
    }

    // ─── UC-08: Manage Menu Catalog ──────────────────────────────────

    private void manageMenuCatalog() {
        System.out.println("\n─── Manage Menu Catalog (Manager) ───");
        System.out.println("  1. Update item price\n  2. Toggle item availability");
        String action = promptString("Select action: ");

        // Show full catalog including out-of-stock
        System.out.println("\n  Full Catalog:");
        menuService.getFullCatalog().forEach(item -> System.out.println("  " + item));

        String itemId = promptString("\nEnter Menu Item ID: ");
        try {
            if (action.equals("1")) {
                BigDecimal newPrice = promptDecimal("Enter new price: $");
                MenuItem updated = menuService.updatePrice(itemId, newPrice);
                System.out.println("  ✅ Price updated: " + updated.getName() +
                        " → $" + updated.getPrice());
            } else if (action.equals("2")) {
                String avail = promptString("Set available? (y/n): ");
                MenuItem updated = menuService.setAvailability(itemId, avail.equalsIgnoreCase("y"));
                System.out.println("  ✅ Availability updated: " + updated.getName() +
                        " → " + (updated.isAvailable() ? "Available" : "OUT OF STOCK"));
            }
        } catch (Exception e) {
            printError(e);
        }
    }

    // ─── View All Orders (utility) ───────────────────────────────────

    private void viewAllOrders() {
        System.out.println("\n═══════════════ 📋  ALL ORDERS ═══════════════");
        List<Order> orders = orderService.getAllOrders();
        if (orders.isEmpty()) {
            System.out.println("  No orders in the system.");
        } else {
            orders.forEach(o -> System.out.printf(
                    "  [%s] Table %-3d | Status: %-10s | Total: $%.2f%n",
                    o.getOrderId(), o.getTableNumber(), o.getStatus(), o.getTotal()));
        }
        System.out.println("═══════════════════════════════════════════════\n");
    }

    // ─── UI Helpers ──────────────────────────────────────────────────

    private void printBanner() {
        System.out.println("""
                ╔══════════════════════════════════════════════════╗
                ║   🍴 Enterprise Restaurant Management System 🍴   ║
                ║         Version 1.0  |  Powered by Spring Boot    ║
                ╚══════════════════════════════════════════════════╝
                """);
    }

    private void printMainMenu() {
        System.out.println("""
                ┌──────────────────────────────────────┐
                │               MAIN MENU              │
                ├──────────────────────────────────────┤
                │  1. View Active Menu      (UC-01)    │
                │  2. Place New Order       (UC-02)    │
                │  3. Modify Pending Order  (UC-03)    │
                │  4. Cancel Order          (UC-04)    │
                │  5. View Kitchen Queue    (UC-05)    │
                │  6. Fulfill Order         (UC-06)    │
                │  7. Process Payment       (UC-07)    │
                │  8. Manage Menu Catalog   (UC-08)    │
                │  9. View All Orders                  │
                │  0. Exit                             │
                └──────────────────────────────────────┘
                """);
        System.out.print("  Select option: ");
    }

    private void printGoodbye() {
        System.out.println("\n  Thank you for using the Restaurant Management System. Goodbye!\n");
    }

    private void printError(Exception e) {
        System.out.println("  ❌ Error: " + e.getMessage());
    }

    private String promptString(String prompt) {
        System.out.print("  " + prompt);
        return scanner.nextLine().trim().toUpperCase();
    }

    private int promptInt(String prompt) {
        while (true) {
            System.out.print("  " + prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  ⚠ Please enter a valid integer.");
            }
        }
    }

    private BigDecimal promptDecimal(String prompt) {
        while (true) {
            System.out.print("  " + prompt);
            try {
                return new BigDecimal(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  ⚠ Please enter a valid decimal number.");
            }
        }
    }
}
