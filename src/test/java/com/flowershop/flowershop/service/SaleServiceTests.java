package com.flowershop.flowershop.service;

import com.flowershop.flowershop.model.Product;
import com.flowershop.flowershop.model.ProductInventory;
import com.flowershop.flowershop.model.User;
import com.flowershop.flowershop.repository.DeliveryRepository;
import com.flowershop.flowershop.repository.OrderItemRepository;
import com.flowershop.flowershop.repository.OrderRepository;
import com.flowershop.flowershop.repository.PaymentRepository;
import com.flowershop.flowershop.repository.ProductInventoryRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SaleServiceTests {

    @Test
    void sellsFromFreshStockWithoutDeductingExpiredBatches() {
        Product product = product();
        ProductInventory expired = batch(1L, product, 2, LocalDate.now().minusDays(1));
        ProductInventory fresh = batch(2L, product, 2, LocalDate.now().plusDays(1));
        SaleService service = service(List.of(expired, fresh));

        service.completeSale(staff(), List.of(product), List.of(1), "WALK-IN", "Cash", null, null);

        assertEquals(2, expired.getQuantityOnHand());
        assertEquals(1, fresh.getQuantityOnHand());
    }

    @Test
    void refusesSaleWhenOnlyExpiredStockIsAvailable() {
        Product product = product();
        ProductInventory expired = batch(1L, product, 2, LocalDate.now().minusDays(1));
        SaleService service = service(List.of(expired));

        assertThrows(IllegalStateException.class,
                () -> service.completeSale(staff(), List.of(product), List.of(1), "WALK-IN", "Cash", null, null));
        assertEquals(2, expired.getQuantityOnHand());
    }

    private SaleService service(List<ProductInventory> batches) {
        OrderRepository orderRepository = mock(OrderRepository.class);
        ProductInventoryRepository inventoryRepository = mock(ProductInventoryRepository.class);
        when(orderRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(inventoryRepository.findAll()).thenReturn(batches);

        return new SaleService(
                orderRepository,
                mock(OrderItemRepository.class),
                mock(PaymentRepository.class),
                inventoryRepository,
                mock(DeliveryRepository.class),
                mock(AuditService.class));
    }

    private Product product() {
        Product product = new Product();
        product.setProductId(1L);
        product.setProductName("Bouquet");
        product.setSellingPrice(new BigDecimal("25.00"));
        return product;
    }

    private ProductInventory batch(Long id, Product product, int quantity, LocalDate expiry) {
        ProductInventory batch = new ProductInventory(
                null, product, quantity, 0, BigDecimal.ONE, LocalDate.now().minusDays(2), expiry);
        batch.setPbatchId(id);
        return batch;
    }

    private User staff() {
        return new User("Staff", "staff", "password", "STAFF");
    }
}
