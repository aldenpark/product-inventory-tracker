package com.access.productInventoryTracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Product Inventory Tracker application.
 * Boots the Spring context and launches the embedded server.
 */
@SpringBootApplication(proxyBeanMethods = false)
public class ProductInventoryTrackerApplication {

    /**
     * Public no-args constructor required for Spring’s
     * configuration enhancement.
     * */
    public ProductInventoryTrackerApplication() {
        //no-op
    }

    /**
     * No-op instance method to ensure this class is not treated as a
     * "utility class" by Checkstyle (which would otherwise require a
     * private constructor).
     */
    @SuppressWarnings("EmptyMethod")
    void noop() {
        // intentionally empty
    }

    /**
     * Starts the application.
     *
     * @param args optional startup arguments
     */
    public static void main(final String[] args) {
        SpringApplication.run(ProductInventoryTrackerApplication.class, args);
    }
}
