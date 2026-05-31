package com.restaurant.repository;

import com.restaurant.factory.MenuItemFactory;
import com.restaurant.model.MenuItem;
import org.springframework.stereotype.Repository;

import java.util.*;

/**
 * Singleton Repository (enforced by Spring @Repository + component scan).
 * Simulates a database using an in-memory LinkedHashMap for ordered retrieval.
 * Seeds the catalog on startup.
 */
@Repository
public class MenuRepository {

    private final Map<String, MenuItem> catalog = new LinkedHashMap<>();

    public MenuRepository() {
        seedCatalog();
    }

    private void seedCatalog() {
        List<MenuItem> items = List.of(
                MenuItemFactory.createAppetizer("Bruschetta",       "Toasted bread with tomato & basil",    6.99),
                MenuItemFactory.createAppetizer("Calamari",         "Crispy fried squid rings",             9.49),
                MenuItemFactory.createMainCourse("Grilled Salmon",  "Atlantic salmon with lemon butter",   22.99),
                MenuItemFactory.createMainCourse("Ribeye Steak",    "12oz prime cut, medium rare",         34.99),
                MenuItemFactory.createMainCourse("Pasta Carbonara", "Creamy egg & pancetta pasta",         16.49),
                MenuItemFactory.createMainCourse("Veggie Burger",   "Black bean patty with avocado",       13.99),
                MenuItemFactory.createDessert("Tiramisu",           "Classic Italian espresso dessert",     7.99),
                MenuItemFactory.createDessert("Cheesecake",         "New York style with berry compote",    7.49),
                MenuItemFactory.createBeverage("Sparkling Water",   "500ml Perrier",                        3.49),
                MenuItemFactory.createBeverage("House Wine",        "Glass of Merlot or Chardonnay",        8.99)
        );
        items.forEach(item -> catalog.put(item.getId(), item));
    }

    public List<MenuItem> findAll() {
        return new ArrayList<>(catalog.values());
    }

    public List<MenuItem> findAvailable() {
        return catalog.values().stream()
                .filter(MenuItem::isAvailable)
                .toList();
    }

    public Optional<MenuItem> findById(String id) {
        return Optional.ofNullable(catalog.get(id));
    }

    public void save(MenuItem item) {
        catalog.put(item.getId(), item);
    }
}
