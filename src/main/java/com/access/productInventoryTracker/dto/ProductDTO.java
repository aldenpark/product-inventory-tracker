package com.access.productInventoryTracker.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * Data Transfer Object (DTO) representing a product.
 *
 * <p>Used for exposing product data through controllers without exposing
 * the entity directly.</p>
 */
public class ProductDTO {

    /** Unique product identifier. */
    private final Long id;

    /** Human-readable product name. */
    @NotBlank(message = "name is required")
    private final String name;

    /** Product price in the default currency, must be non-negative. */
    @Min(value = 0, message = "price must be >= 0")
    private final double price;

    /** Product category label. */
    @NotBlank(message = "category is required")
    private final String category;

    /** Availability flag; true if in stock/available. */
    private final boolean available;

    /**
     * Creates a product DTO with all fields.
     *
     * @param productId unique product identifier
     * @param productName product name
     * @param productPrice product price
     * @param productCategory product category
     * @param isAvailable availability flag ({@code true} if available)
     */
    public ProductDTO(
            final Long productId,
            final String productName,
            final double productPrice,
            final String productCategory,
            final boolean isAvailable) {
        this.id = productId;
        this.name = productName;
        this.price = productPrice;
        this.category = productCategory;
        this.available = isAvailable;
    }

    /** @return the product identifier */
    public Long getId() {
        return id;
    }

    /** @return the product name */
    public String getName() {
        return name;
    }

    /** @return the product price */
    public double getPrice() {
        return price;
    }

    /** @return the product category */
    public String getCategory() {
        return category;
    }

    /** @return {@code true} if the product is available, else {@code false} */
    public boolean isAvailable() {
        return available;
    }
}
