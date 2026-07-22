package com.anurag.smartinventry.repository;

import com.anurag.smartinventry.entity.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SaleRepository extends JpaRepository<Sale, Long> {
    @Query("SELECT COALESCE(SUM(s.totalPrice),0) FROM Sale s")
    Double getTotalRevenue();

    long count();

    @Query("SELECT COUNT(s) FROM Sale s WHERE s.saleDate = CURRENT_DATE")
    long getTodaySales();

    @Query(value = """
SELECT p.name
FROM sales s
JOIN products p ON s.product_id = p.id
GROUP BY p.name
ORDER BY SUM(s.quantity) DESC
LIMIT 1
""", nativeQuery = true)
    String getTopSellingProduct();

}