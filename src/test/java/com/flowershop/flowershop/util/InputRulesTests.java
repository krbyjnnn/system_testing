package com.flowershop.flowershop.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InputRulesTests {

    @Test
    void acceptsValidAddressesFromAnyDomain() {
        assertTrue(InputRules.isEmail("test@domain.com"));
        assertTrue(InputRules.isEmail("name+tag@sub.example.org"));
    }

    @Test
    void rejectsMalformedAddresses() {
        assertFalse(InputRules.isEmail(null));
        assertFalse(InputRules.isEmail(".name@example.com"));
        assertFalse(InputRules.isEmail("name..last@example.com"));
        assertFalse(InputRules.isEmail("name@-example.com"));
        assertFalse(InputRules.isEmail("name@example"));
    }
}
