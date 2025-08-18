package com.access.productInventoryTracker;

import com.access.productInventoryTracker.model.Product;
import com.access.productInventoryTracker.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Full-application smoke tests with an embedded server (RANDOM_PORT) and in-memory H2.
 *
 * <p>These tests verify that the Spring context boots, HTTP endpoints respond,
 * and repository queries behave as expected using a tiny test-only seed.</p>
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ProductInventoryTrackerApplicationTests {

    @Autowired TestRestTemplate http;
    @Autowired ProductRepository productRepository;

	/** Boots successfully — baseline sanity check. */
    @Test
    void contextLoads() {
        // no-op
    }

	/** GET / should return the HTML landing string and include a link to /products. */
    @Test
    void home_returnsHtmlWithProductsLink() {
        var body = http.getForObject("/", String.class);
        assertThat(body).contains("Product Inventory Tracker API is running");
        assertThat(body).contains("/products"); // link present
    }

	/** GET /products should return a JSON array with seeded items. */
    @Test
    void products_endpoint_returnsSeededData() {
        var response = http.getForEntity("/products", ProductDTOList.class);
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        var body = response.getBody();
        assertThat(body).as("response body").isNotNull();
        if (body != null) {
            assertThat(body.size()).isGreaterThanOrEqualTo(2);
            assertThat(body.stream().map(p -> p.name)).contains("Laptop", "Blender");
        }
    }

	/** JPA round-trip: persist a Product and read it back with matching fields. */
    @Test
    void jpa_roundTrip_persistAndReadBack() {
        Product saved = productRepository.save(new Product(null, "Test Item", 42.0, "Accessories", true));
        Product found = productRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getName()).isEqualTo("Test Item");
        assertThat(found.getPrice()).isEqualTo(42.0);
        assertThat(found.getCategory()).isEqualTo("Accessories");
        assertThat(found.isAvailable()).isTrue();
    }

	/**
     * Repository JPQL behavior: category match is case/trim-insensitive,
     * results include only available items, ordered by price desc.
     */
    @Test
    void repository_query_category_isCaseTrimAware_filtersAvailable_ordersByPriceDesc() {
        // JPQL: LOWER(TRIM(:category)), available=true, ORDER BY price DESC
        List<Product> results = productRepository.findByCategory("  ELECTRONICS  ");
        assertThat(results).isNotEmpty();

        // All results must be available
        assertThat(results).allMatch(Product::isAvailable);

        // Case/trim-insensitive match; stored casing preserved
        assertThat(results.stream().map(Product::getCategory)).contains("Electronics");

        // Price is descending (verified at repo layer)
        assertThat(results).isSortedAccordingTo((a, b) -> Double.compare(b.getPrice(), a.getPrice()));

        // Ensure the unavailable "Smartphone" from seed is not present
        assertThat(results.stream().map(Product::getName)).doesNotContain("Smartphone");
    }

    // ---- Endpoint tests (avoid duplicating JPQL assertions) ----

	/** GET /products/category/{category} returns only available products for that category. */
    @Test
    void products_category_returnsOnlyAvailable() {
        // Endpoint should surface only available Electronics (repo enforces this)
        var body = http.getForEntity("/products/category/Electronics", ProductDTOList.class).getBody();
        assertThat(body).isNotNull().isNotEmpty();
        // Do NOT re-check sort/casing here (covered by repo test)
        assertThat(body).allMatch(p -> p.available);
        // Also ensure the unavailable seed item is not present at the endpoint
        if (body != null) {
            assertThat(body.stream().map(p -> p.name)).doesNotContain("Smartphone");
        }
    }

	/** GET /products/price?min=&max= returns items within inclusive bounds. */
    @Test
    void products_priceRange_isInclusive_andRespectsBounds() {
        // Should include Blender(150) and Speaker(300), inclusive bounds
        var body = http.getForEntity("/products/price?min=150&max=300", ProductDTOList.class).getBody();
        assertThat(body).isNotNull();
        if (body != null) {
            assertThat(body.stream().map(p -> p.name)).contains("Blender", "Speaker");
            assertThat(body).allMatch(p -> p.price >= 150.0 && p.price <= 300.0);
        }
    }

	/** GET /products/availability?available=true returns only items with available=true. */
    @Test
    void products_availability_true_returnsOnlyAvailable() {
        var body = http.getForEntity("/products/availability?available=true", ProductDTOList.class).getBody();
        assertThat(body).isNotNull().isNotEmpty();
        assertThat(body).allMatch(p -> p.available);
    }

	/** GET /products/availability?available=false returns only items with available=false. */
    @Test
    void products_availability_false_returnsOnlyUnavailable() {
        var body = http.getForEntity("/products/availability?available=false", ProductDTOList.class).getBody();
        assertThat(body).isNotNull();
        // Seed has one unavailable "Smartphone"
        if (body != null) {
            assertThat(body.stream().map(p -> p.name)).contains("Smartphone");
            assertThat(body).allMatch(p -> !p.available);
        }
    }

	/** GET /products/search?name= returns items whose name contains the substring (case-insensitive). */
    @Test
    void products_search_byName_returnsMatches() {
        var body = http.getForEntity("/products/search?name=lap",
                ProductDTOList.class).getBody();
        assertThat(body).isNotNull();
        if (body != null) {
            assertThat(body.stream().map(p -> p.name))
                .anyMatch(n -> n.toLowerCase().contains("lap"));
        }
    }

    /** Minimal DTO so {@link TestRestTemplate} can deserialize the array returned by /products. */
    static class ProductDTO {
        public Long id;
        public String name;
        public double price;
        public String category;
        public boolean available;
    }

	/** JSON list wrapper for convenience in endpoint calls. */
    static class ProductDTOList extends java.util.ArrayList<ProductDTO> { }

    /**
     * Test-only seeder (runs in this test slice/profile) so endpoints have data.
     * Uses a small, known set of products to keep assertions predictable.
     */
    @TestConfiguration
    static class SeedConfig {
        @Bean
        CommandLineRunner seed(ProductRepository repo) {
            return args -> {
                if (repo.count() == 0) {
                    repo.save(new Product(null, "Laptop", 1500.0, "Electronics", true));
                    repo.save(new Product(null, "Smartphone", 800.0, "electronics", false)); // different casing, unavailable
                    repo.save(new Product(null, "Speaker", 300.0, "Electronics", true));
                    repo.save(new Product(null, "Blender", 150.0, "Home Appliances", true));
                }
            };
        }
    }
}
