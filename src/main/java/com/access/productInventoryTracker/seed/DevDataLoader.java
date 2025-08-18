package com.access.productInventoryTracker.seed;

import com.access.productInventoryTracker.model.Product;
import com.access.productInventoryTracker.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Development-only data seeder.
 * Runs at startup when the {@code dev} profile is active,
 * inserting sample products if the table is empty.
 */
@Component
@Profile("dev")
public class DevDataLoader implements CommandLineRunner {

    /** Logger for dev seeding operations. */
    private static final Logger LOG =
        LoggerFactory.getLogger(DevDataLoader.class);

    /** Repository for persisting product data. */
    private final ProductRepository repo;

    /** Price for Laptop in USD. */
    private static final double PRICE_LAPTOP = 1500.0;
    /** Price for Smartphone in USD. */
    private static final double PRICE_SMARTPHONE = 800.0;
    /** Price for Coffee Maker in USD. */
    private static final double PRICE_COFFEE_MAKER = 100.0;
    /** Price for Blender in USD. */
    private static final double PRICE_BLENDER = 150.0;
    /** Price for T-Shirt in USD. */
    private static final double PRICE_TSHIRT = 30.0;
    /** Price for Jeans in USD. */
    private static final double PRICE_JEANS = 45.0;
    /** Price for Desk Lamp in USD. */
    private static final double PRICE_DESK_LAMP = 89.99;
    /** Price for Wall Art in USD. */
    private static final double PRICE_WALL_ART = 120.0;
    /** Price for Sneakers in USD. */
    private static final double PRICE_SNEAKERS = 75.0;
    /** Price for Wristwatch in USD. */
    private static final double PRICE_WRISTWATCH = 250.0;
    /** Price for Backpack in USD. */
    private static final double PRICE_BACKPACK = 60.0;
    /** Price for Microwave Oven in USD. */
    private static final double PRICE_MICROWAVE = 99.0;
    /** Price for Floor Rug in USD. */
    private static final double PRICE_FLOOR_RUG = 150.0;
    /** Price for Speaker in USD. */
    private static final double PRICE_SPEAKER = 300.0;
    /** Price for E-reader in USD. */
    private static final double PRICE_EREADER = 200.0;
    /** Price for Gaming Console in USD. */
    private static final double PRICE_CONSOLE = 499.99;
    /** Price for Office Chair in USD. */
    private static final double PRICE_OFFICE_CHAIR = 220.0;
    /** Price for Pen Set in USD. */
    private static final double PRICE_PEN_SET = 29.99;
    /** Price for Mountain Bike in USD. */
    private static final double PRICE_MTN_BIKE = 489.0;
    /** Price for Camping Tent in USD. */
    private static final double PRICE_TENT = 270.0;

    /**
     * Creates a DevDataLoader with a repository.
     *
     * @param productRepository the product repository
     */
    public DevDataLoader(final ProductRepository productRepository) {
        this.repo = productRepository;
    }

    /**
     * Seeds a set of products on startup if none exist.
     *
     * @param args command-line arguments
     */
    @Override
    @Transactional
    public void run(final String... args) {
        final long count = repo.count();
        if (count > 0) {
            LOG.info(
                "Dev seed skipped: {} products already present.",
                count
            );
            return;
        }

        repo.saveAll(
            List.of(
                new Product(
                    null, "Laptop", PRICE_LAPTOP, "Electronics", true
                ),
                new Product(
                    null, "Smartphone", PRICE_SMARTPHONE,
                    "Electronics", false
                ),
                new Product(
                    null, "Coffee Maker", PRICE_COFFEE_MAKER,
                    "Home Appliances", true
                ),
                new Product(
                    null, "Blender", PRICE_BLENDER,
                    "Home Appliances", true
                ),
                new Product(
                    null, "T-Shirt", PRICE_TSHIRT, "Apparel", true
                ),
                new Product(
                    null, "Jeans", PRICE_JEANS, "Apparel", true
                ),
                new Product(
                    null, "Desk Lamp", PRICE_DESK_LAMP,
                    "Home Appliances", false
                ),
                new Product(
                    null, "Wall Art", PRICE_WALL_ART,
                    "Home Decor", true
                ),
                new Product(
                    null, "Sneakers", PRICE_SNEAKERS, "Apparel", true
                ),
                new Product(
                    null, "Wristwatch", PRICE_WRISTWATCH,
                    "Accessories", false
                ),
                new Product(
                    null, "Backpack", PRICE_BACKPACK,
                    "Accessories", true
                ),
                new Product(
                    null, "Microwave Oven", PRICE_MICROWAVE,
                    "Home Appliances", false
                ),
                new Product(
                    null, "Floor Rug", PRICE_FLOOR_RUG,
                    "Home Decor", true
                ),
                new Product(
                    null, "Speaker", PRICE_SPEAKER, "Electronics", true
                ),
                new Product(
                    null, "E-reader", PRICE_EREADER,
                    "Electronics", false
                ),
                new Product(
                    null, "Gaming Console", PRICE_CONSOLE,
                    "Electronics", true
                ),
                new Product(
                    null, "Office Chair", PRICE_OFFICE_CHAIR,
                    "Office Supplies", true
                ),
                new Product(
                    null, "Pen Set", PRICE_PEN_SET,
                    "Office Supplies", true
                ),
                new Product(
                    null, "Mountain Bike", PRICE_MTN_BIKE,
                    "Outdoor", true
                ),
                new Product(
                    null, "Camping Tent", PRICE_TENT,
                    "Outdoor", false
                )
            )
        );

        LOG.info(
            "Dev seed completed: {} products inserted.",
            repo.count()
        );
    }
}
