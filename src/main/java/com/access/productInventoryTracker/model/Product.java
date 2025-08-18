package com.access.productInventoryTracker.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

/**
 * JPA entity representing a product in the inventory.
 *
 * <p>Mapped to the {@code product} table via JPA.</p>
 */
@Entity
@Table(
    name = "product",
    indexes = {
        @Index(name = "idx_product_category", columnList = "category"),
        @Index(name = "idx_product_available", columnList = "available")
    }
)
public class Product {

    /** Primary key identifier. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Human-readable product name. */
    @Column(nullable = false)
    private String name;

    /** Product price in default currency. */
    @Column(nullable = false)
    private double price;

    /** Category label for this product. */
    @Column(nullable = false)
    private String category;

    /** Availability flag; true if in stock. */
    @Column(nullable = false)
    private boolean available;

    /** Default constructor required by JPA. */
    public Product() {
        // no-op
    }

    /**
     * Creates a product with all fields.
     *
     * @param productId unique identifier
     * @param productName product name
     * @param productPrice product price
     * @param productCategory product category
     * @param isAvailable availability flag
     */
    public Product(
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

    /**
     * Sets the product identifier.
     *
     * @param newId the identifier to set
     */
    public void setId(final Long newId) {
        this.id = newId;
    }

    /** @return the product name */
    public String getName() {
        return name;
    }

    /**
     * Sets the product name.
     *
     * @param newName the name to set
     */
    public void setName(final String newName) {
        this.name = newName;
    }

    /** @return the product price */
    public double getPrice() {
        return price;
    }

    /**
     * Sets the product price.
     *
     * @param newPrice the price to set
     */
    public void setPrice(final double newPrice) {
        this.price = newPrice;
    }

    /** @return the product category */
    public String getCategory() {
        return category;
    }

    /**
     * Sets the product category.
     *
     * @param newCategory the category to set
     */
    public void setCategory(final String newCategory) {
        this.category = newCategory;
    }

    /** @return true if the product is available */
    public boolean isAvailable() {
        return available;
    }

    /**
     * Sets the availability flag.
     *
     * @param newAvailable availability to set
     */
    public void setAvailable(final boolean newAvailable) {
        this.available = newAvailable;
    }

    /** For logging/debugging. */
    @Override
    public String toString() {
        return "Product{"
            + "id=" + id
            + ", name='" + name + '\''
            + ", price=" + price
            + ", category='" + category + '\''
            + ", available=" + available
            + '}';
    }
}
