package com.access.productInventoryTracker.repository;

import com.access.productInventoryTracker.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for managing {@link Product} entities.
 * <p>
 * Extends {@link JpaRepository} to provide standard CRUD operations,
 * and defines a few custom queries for filtering.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Finds all available products by category, ignoring case and whitespace,
     * ordered by price descending.
     *
     * @param category category name to match (case/whitespace-insensitive)
     * @return list of matching products
     */
    @Query("""
        SELECT p FROM Product p
        WHERE p.available = true
        AND LOWER(TRIM(p.category)) = LOWER(TRIM(:category))
        ORDER BY p.price DESC
        """)
    List<Product> findByCategory(@Param("category") String category);

    /**
     * Finds products within a given price range (inclusive).
     *
     * @param min minimum price
     * @param max maximum price
     * @return list of products within the range
     */
    List<Product> findByPriceBetween(double min, double max);

    /**
     * Finds products by availability flag.
     *
     * @param available availability status
     * @return list of products with the given availability
     */
    List<Product> findByAvailable(boolean available);

    /**
     * Find all products whose name contains given substring, case-insensitive.
     *
     * <p>For example, searching with {@code "lap"} would match both
     * {@code "Laptop"} and {@code "Gaming Laptop"}.</p>
     *
     * @param namePart partial name to search for (case-insensitive)
     * @return list of matching products, possibly empty but never {@code null}
     */
    List<Product> findByNameContainingIgnoreCase(String namePart);
}
