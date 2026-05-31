package com.restaurant.repository;

import com.restaurant.model.MenuItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class MenuRepositoryTest {

    private MenuRepository menuRepository;

    @BeforeEach
    void setUp() {
        menuRepository = new MenuRepository();
    }

    @Test
    @DisplayName("Catalog seeds with 10 items on initialization")
    void catalog_seedsCorrectly() {
        assertEquals(10, menuRepository.findAll().size());
    }

    @Test
    @DisplayName("findAvailable excludes out-of-stock items")
    void findAvailable_excludesOutOfStock() {
        // Mark one item unavailable
        MenuItem first = menuRepository.findAll().get(0);
        first.setAvailable(false);
        menuRepository.save(first);

        List<MenuItem> available = menuRepository.findAvailable();
        assertTrue(available.stream().allMatch(MenuItem::isAvailable));
        assertEquals(9, available.size());
    }

    @Test
    @DisplayName("findById returns correct item")
    void findById_returnsCorrectItem() {
        MenuItem expected = menuRepository.findAll().get(0);
        Optional<MenuItem> result = menuRepository.findById(expected.getId());
        assertTrue(result.isPresent());
        assertEquals(expected.getId(), result.get().getId());
    }

    @Test
    @DisplayName("findById returns empty for unknown ID")
    void findById_unknownId_returnsEmpty() {
        assertTrue(menuRepository.findById("INVALID").isEmpty());
    }

    @Test
    @DisplayName("UC-08: Price update persists in repository")
    void updatePrice_persistsCorrectly() {
        MenuItem item = menuRepository.findAll().get(0);
        item.updatePrice(new BigDecimal("99.99"));
        menuRepository.save(item);

        MenuItem reloaded = menuRepository.findById(item.getId()).orElseThrow();
        assertEquals(0, new BigDecimal("99.99").compareTo(reloaded.getPrice()));
    }
}
