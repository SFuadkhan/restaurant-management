package com.restaurant.factory;

import com.restaurant.model.MenuItem;
import com.restaurant.model.enums.MenuCategory;

import java.math.BigDecimal;

/**
 * Factory Pattern: Centralizes MenuItem creation, ensuring all instances
 * are constructed with validated, consistent data.
 */
public final class MenuItemFactory {

    private MenuItemFactory() {}

    public static MenuItem createAppetizer(String name, String description, double price) {
        return new MenuItem(name, description, MenuCategory.APPETIZER, BigDecimal.valueOf(price));
    }

    public static MenuItem createMainCourse(String name, String description, double price) {
        return new MenuItem(name, description, MenuCategory.MAIN_COURSE, BigDecimal.valueOf(price));
    }

    public static MenuItem createDessert(String name, String description, double price) {
        return new MenuItem(name, description, MenuCategory.DESSERT, BigDecimal.valueOf(price));
    }

    public static MenuItem createBeverage(String name, String description, double price) {
        return new MenuItem(name, description, MenuCategory.BEVERAGE, BigDecimal.valueOf(price));
    }
}
