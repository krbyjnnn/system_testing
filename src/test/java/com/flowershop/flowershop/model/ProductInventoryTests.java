package com.flowershop.flowershop.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductInventoryTests {

    @Test
    void expiryDateIsValidThroughThatDay() {
        ProductInventory batch = new ProductInventory();
        LocalDate today = LocalDate.of(2026, 12, 16);
        batch.setExpiryDate(today);

        assertFalse(batch.isExpiredOn(today));
        assertTrue(batch.isExpiredOn(today.plusDays(1)));
    }

    @Test
    void missingExpiryDateDoesNotMakeBatchExpired() {
        ProductInventory batch = new ProductInventory();

        assertFalse(batch.isExpiredOn(LocalDate.of(2026, 12, 16)));
    }
}
