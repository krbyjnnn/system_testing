package com.flowershop.flowershop.repository;

import com.flowershop.flowershop.model.Category;
import com.flowershop.flowershop.model.Component;
import com.flowershop.flowershop.model.ComponentInventory;
import com.flowershop.flowershop.model.Product;
import com.flowershop.flowershop.model.ProductInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;
import java.time.LocalDate;

public interface ComponentInventoryRepository extends JpaRepository<ComponentInventory, Long> {

    List<ComponentInventory> findByComponentComponentId(Long componentId);

    List<ComponentInventory> findBySupplierSupplierId(Long supplierId);

    // Every delivery item from all suppliers (walk-ins included), newest first
    @Query("SELECT ci FROM ComponentInventory ci JOIN ci.sdelivery sd "
            + "ORDER BY ci.dateReceived DESC, ci.cbatchId DESC")
    List<ComponentInventory> findAllDelivered();

    // Everything a supplier delivered (through its deliveries), newest first
    @Query("SELECT ci FROM ComponentInventory ci WHERE ci.sdelivery.supplier.supplierId = :supplierId "
            + "ORDER BY ci.dateReceived DESC, ci.cbatchId DESC")
    List<ComponentInventory> findDeliveredBySupplier(@org.springframework.data.repository.query.Param("supplierId") Long supplierId);

    // Out of stock, returned separately from the low-stock query so the dashboard can show them as two cards.
    @Query(value =
            "SELECT * FROM (" +
            "  SELECT 'Component' AS itemType, c.name AS itemName, cat.name AS categoryName, " +
            "         CAST(COALESCE(SUM(ci.quantity_on_hand), 0) AS SIGNED) AS quantityOnHand " +
            "  FROM component c " +
            "  LEFT JOIN component_inventory ci ON ci.component_id = c.component_id " +
            "  LEFT JOIN category cat ON cat.category_id = c.category_id " +
            "  GROUP BY c.component_id, c.name, cat.name " +
            "  HAVING COALESCE(SUM(ci.quantity_on_hand), 0) = 0" +
            ") s " +
            "ORDER BY s.itemName ASC",
            countQuery =
            "SELECT COUNT(*) FROM (" +
            "  SELECT c.component_id " +
            "  FROM component c " +
            "  LEFT JOIN component_inventory ci ON ci.component_id = c.component_id " +
            "  GROUP BY c.component_id " +
            "  HAVING COALESCE(SUM(ci.quantity_on_hand), 0) = 0" +
            ") s",
            nativeQuery = true)
    List<LowStockRow> findOutOfStock();

    // Low stock items (one row per item): products and components whose total on-hand across all batches
    // is at or below their reorder level. Components with no batches at all are included too (on-hand 0).
    @Query(value =
            "SELECT * FROM (" +
            "  SELECT 'Product' AS itemType, p.product_name AS itemName, cat.name AS categoryName, " +
            "         CAST(SUM(pi.quantity_on_hand) AS SIGNED) AS quantityOnHand " +
            "  FROM product_inventory pi " +
            "  JOIN product p ON p.product_id = pi.product_id " +
            "  LEFT JOIN category cat ON cat.category_id = p.category_id " +
            "  GROUP BY p.product_id, p.product_name, cat.name " +
            "  HAVING SUM(pi.quantity_on_hand) <= MAX(pi.reorder_level) " +
            "  UNION ALL " +
            "  SELECT 'Component' AS itemType, c.name AS itemName, cat.name AS categoryName, " +
            "         CAST(COALESCE(SUM(ci.quantity_on_hand), 0) AS SIGNED) AS quantityOnHand " +
            "  FROM component c " +
            "  LEFT JOIN component_inventory ci ON ci.component_id = c.component_id " +
            "  LEFT JOIN category cat ON cat.category_id = c.category_id " +
            "  GROUP BY c.component_id, c.name, c.reorder_level, cat.name " +
            "  HAVING COALESCE(SUM(ci.quantity_on_hand), 0) <= c.reorder_level " +
            "  ORDER BY quantityOnHand ASC, itemName ASC " +
            ") s",
            countQuery =
            "SELECT COUNT(*) FROM (" +
            "  SELECT p.product_id " +
            "  FROM product_inventory pi " +
            "  JOIN product p ON p.product_id = pi.product_id " +
            "  GROUP BY p.product_id " +
            "  HAVING SUM(pi.quantity_on_hand) <= MAX(pi.reorder_level) " +
            "  UNION ALL " +
            "  SELECT c.component_id " +
            "  FROM component c " +
            "  LEFT JOIN component_inventory ci ON ci.component_id = c.component_id " +
            "  GROUP BY c.component_id, c.reorder_level " +
            "  HAVING COALESCE(SUM(ci.quantity_on_hand), 0) <= c.reorder_level " +
            ") s",
            nativeQuery = true)
    List<LowStockRow> findLowStock();

    // Expired stock still on the shelf, plus spoilage that was logged
    @Query(value =
            "SELECT * FROM (" +
            "  SELECT 'Product' AS itemType, p.product_name AS itemName, pi.quantity_on_hand AS quantityOnHand, " +
            "         CAST(pi.expiry_date AS CHAR) AS expiryDate " +
            "  FROM product_inventory pi " +
            "  JOIN product p ON p.product_id = pi.product_id " +
            "  WHERE pi.expiry_date < CURDATE() AND pi.quantity_on_hand > 0 " +
            "  UNION ALL " +
            "  SELECT 'Component', c.name, ci.quantity_on_hand, CAST(ci.expiry_date AS CHAR) " +
            "  FROM component_inventory ci " +
            "  JOIN component c ON c.component_id = ci.component_id " +
            "  WHERE ci.expiry_date < CURDATE() AND ci.quantity_on_hand > 0" +
            ") s " +
            "ORDER BY s.expiryDate DESC",
            countQuery =
            "SELECT COUNT(*) FROM (" +
            "  SELECT pi.pbatch_id " +
            "  FROM product_inventory pi " +
            "  WHERE pi.expiry_date < CURDATE() AND pi.quantity_on_hand > 0 " +
            "  UNION ALL " +
            "  SELECT ci.cbatch_id " +
            "  FROM component_inventory ci " +
            "  WHERE ci.expiry_date < CURDATE() AND ci.quantity_on_hand > 0" +
            ") s",
            nativeQuery = true)
    List<SpoilageRow> findSpoilage();

    // Expired stock still on the shelf, plus spoilage that was logged
    @Query(value =
            "SELECT COALESCE(SUM(s.cost), 0) FROM (" +
            "  SELECT pi.quantity_on_hand * pi.unit_cost AS cost " +
            "  FROM product_inventory pi " +
            "  WHERE pi.expiry_date >= :startDate AND pi.expiry_date < CURDATE() AND pi.quantity_on_hand > 0 " +
            "  UNION ALL " +
            "  SELECT ci.quantity_on_hand * ci.unit_cost " +
            "  FROM component_inventory ci " +
            "  WHERE ci.expiry_date >= :startDate AND ci.expiry_date < CURDATE() AND ci.quantity_on_hand > 0 " +
            "  UNION ALL " +
            "  SELECT sl.quantity * sl.unit_cost " +
            "  FROM spoilage_log sl " +
            "  WHERE sl.logged_at >= :startDate " +
            ") s",
            nativeQuery = true)
    BigDecimal sumSpoilageCostSince(@Param("startDate") LocalDate startDate);

    // Spoilage cost per day, same rules as sumSpoilageCostSince: stock that expired that day and is still
    // on the shelf, plus spoilage logged that day
    @Query(value =
            "SELECT s.period AS period, COALESCE(SUM(s.cost), 0) AS sales FROM (" +
            "  SELECT CAST(pi.expiry_date AS CHAR) AS period, pi.quantity_on_hand * pi.unit_cost AS cost " +
            "  FROM product_inventory pi " +
            "  WHERE pi.expiry_date >= :startDate AND pi.expiry_date < :endDate " +
            "  AND pi.expiry_date < CURDATE() AND pi.quantity_on_hand > 0 " +
            "  UNION ALL " +
            "  SELECT CAST(ci.expiry_date AS CHAR), ci.quantity_on_hand * ci.unit_cost " +
            "  FROM component_inventory ci " +
            "  WHERE ci.expiry_date >= :startDate AND ci.expiry_date < :endDate " +
            "  AND ci.expiry_date < CURDATE() AND ci.quantity_on_hand > 0 " +
            "  UNION ALL " +
            "  SELECT CAST(DATE(sl.logged_at) AS CHAR), sl.quantity * sl.unit_cost " +
            "  FROM spoilage_log sl " +
            "  WHERE sl.logged_at >= :startDate AND sl.logged_at < :endDate " +
            ") s " +
            "GROUP BY s.period " +
            "ORDER BY s.period",
            nativeQuery = true)
    List<SalesPoint> findDailySpoilage(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}