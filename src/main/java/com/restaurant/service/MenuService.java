package com.restaurant.service;

import com.restaurant.model.MenuItem;
import com.restaurant.repository.MenuRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Handles UC-01 (View Menu) and UC-08 (Manage Menu Catalog).
 */
@Service
public class MenuService {

    private final MenuRepository menuRepository;

    public MenuService(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    /** UC-01: Returns all available menu items */
    public List<MenuItem> getActiveMenu() {
        return menuRepository.findAvailable();
    }

    /** UC-01: Returns entire catalog including out-of-stock (for Manager) */
    public List<MenuItem> getFullCatalog() {
        return menuRepository.findAll();
    }

    /** UC-08: Manager updates item price */
    public MenuItem updatePrice(String itemId, BigDecimal newPrice) {
        MenuItem item = findOrThrow(itemId);
        item.updatePrice(newPrice);
        menuRepository.save(item);
        return item;
    }

    /** UC-08: Manager toggles item availability */
    public MenuItem setAvailability(String itemId, boolean available) {
        MenuItem item = findOrThrow(itemId);
        item.setAvailable(available);
        menuRepository.save(item);
        return item;
    }

    public MenuItem findById(String itemId) {
        return findOrThrow(itemId);
    }

    private MenuItem findOrThrow(String itemId) {
        return menuRepository.findById(itemId)
                .orElseThrow(() -> new NoSuchElementException("Menu item not found: " + itemId));
    }
}
