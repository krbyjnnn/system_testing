package com.flowershop.flowershop.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHasherTests {

    @Test
    void hashesPasswordsWithUniqueSaltsAndVerifiesThem() {
        String first = PasswordHasher.hash("correct horse");
        String second = PasswordHasher.hash("correct horse");

        assertNotEquals(first, second);
        assertTrue(PasswordHasher.isHashed(first));
        assertTrue(PasswordHasher.matches("correct horse", first));
        assertFalse(PasswordHasher.matches("wrong password", first));
    }

    @Test
    void verifiesLegacyPlainTextForLoginMigration() {
        assertTrue(PasswordHasher.matches("legacy password", "legacy password"));
        assertFalse(PasswordHasher.matches("wrong password", "legacy password"));
        assertFalse(PasswordHasher.isHashed("legacy password"));
    }
}
