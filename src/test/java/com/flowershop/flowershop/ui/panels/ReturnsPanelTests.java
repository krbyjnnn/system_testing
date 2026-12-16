package com.flowershop.flowershop.ui.panels;

import com.flowershop.flowershop.model.Order;
import com.flowershop.flowershop.model.OrderItem;
import com.flowershop.flowershop.model.Returns;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReturnsPanelTests {

    @Test
    void capsRefundAtOriginalSaleValueForSelectedQuantity() {
        OrderItem item = orderItem(1L, 2, "999.00", "1998.00");

        assertEquals(0, ReturnsPanel.maxRefundFor(item, 1, List.of()).compareTo(new BigDecimal("999.00")));
        assertEquals(0, ReturnsPanel.maxRefundFor(item, 2, List.of()).compareTo(new BigDecimal("1998.00")));
    }

    @Test
    void subtractsEarlierNonFailedRefundsFromRemainingLineValue() {
        OrderItem item = orderItem(1L, 2, "999.00", "1998.00");
        Returns pending = new Returns(null, item, "reason", 1, new BigDecimal("1500.00"), "To Return");

        assertEquals(0, ReturnsPanel.maxRefundFor(item, 1, List.of(pending)).compareTo(new BigDecimal("498.00")));
    }

    @Test
    void failedReturnDoesNotReduceRemainingRefundableValue() {
        OrderItem item = orderItem(1L, 2, "999.00", "1998.00");
        Returns failed = new Returns(null, item, "reason", 1, new BigDecimal("1500.00"), "Failed to Return");

        assertEquals(0, ReturnsPanel.maxRefundFor(item, 1, List.of(failed)).compareTo(new BigDecimal("999.00")));
    }

    @Test
    void unpaidOrdersAreNotEligibleForReturns() {
        Order order = new Order(null, null, "PICK-UP", "PENDING", null, null, new BigDecimal("100.00"));

        assertFalse(ReturnsPanel.isFullyPaid(order, new BigDecimal("30.00")));
        assertTrue(ReturnsPanel.isFullyPaid(order, new BigDecimal("100.00")));
    }

    private OrderItem orderItem(Long id, int quantity, String unitPrice, String subtotal) {
        OrderItem item = new OrderItem(quantity, new BigDecimal(unitPrice), new BigDecimal(subtotal), null, null);
        item.setOrderItemId(id);
        return item;
    }
}
