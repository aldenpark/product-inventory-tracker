package com.access.productInventoryTracker.service;

import com.access.productInventoryTracker.dto.ProductDTO;
import com.access.productInventoryTracker.model.Product;
import com.access.productInventoryTracker.repository.ProductRepository;
import com.access.productInventoryTracker.web.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ProductService}.
 *
 * <p>Repository calls are mocked with Mockito. These tests focus on:
 * mapping to DTOs, parameter handling (e.g., range normalization),
 * and correct repository interaction/exception behavior.</p>
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock private ProductRepository productRepository;
    @InjectMocks private ProductService productService;

    // ===== Helpers =====

    /** Sample dataset used by helper filters to simulate DB results. */
    private List<Product> sampleProducts() {
        return Arrays.asList(
            new Product(1L, "Laptop", 1500.0, "Electronics", true),
            new Product(2L, "Smartphone", 800.0, "electronics", false),   // lowercase on purpose
            new Product(3L, "Coffee Maker", 100.0, "Home Appliances", true),
            new Product(4L, "Blender", 150.0, "Home Appliances", true),
            new Product(5L, "T-Shirt", 30.0, "Apparel", true),
            new Product(6L, "Jeans", 45.0, "Apparel", true),
            new Product(7L, "Desk Lamp", 89.99, "Home Appliances", false),
            new Product(8L, "Wall Art", 120.0, "Home Decor", true),
            new Product(9L, "Sneakers", 75.0, "Apparel", true),
            new Product(10L, "Wristwatch", 250.0, "Accessories", false),
            new Product(11L, "Backpack", 60.0, "Accessories", true),
            new Product(12L, "Microwave Oven", 99.0, "Home Appliances", false),
            new Product(13L, "Floor Rug", 150.0, "Home Decor", true),
            new Product(14L, "Speaker", 300.0, "Electronics", true),
            new Product(15L, "E-reader", 200.0, "Electronics", false),
            new Product(16L, "Gaming Console", 499.99, "Electronics", true),
            new Product(17L, "Office Chair", 220.0, "Office Supplies", true),
            new Product(18L, "Pen Set", 29.99, "Office Supplies", true),
            new Product(19L, "Mountain Bike", 489.0, "Outdoor", true),
            new Product(20L, "Camping Tent", 270.0, "Outdoor", false)
        );
    }

    /** Mimics repo’s category query (case/trim insensitive match). */
    private List<Product> filterByCategory(String cat) {
        String want = cat == null ? "" : cat.trim().toLowerCase(Locale.ROOT);
        return sampleProducts().stream()
            .filter(p -> {
                String have = p.getCategory() == null ? "" : p.getCategory().trim().toLowerCase(Locale.ROOT);
                return have.equals(want);
            })
            .collect(Collectors.toList());
    }

    /** Inclusive price filter with min/max normalization. */
    private List<Product> filterByPrice(double min, double max) {
        double lo = Math.min(min, max), hi = Math.max(min, max);
        return sampleProducts().stream()
            .filter(p -> p.getPrice() >= lo && p.getPrice() <= hi)
            .collect(Collectors.toList());
    }

    /** Filters by availability flag. */
    private List<Product> filterByAvailable(boolean available) {
        return sampleProducts().stream()
            .filter(p -> p.isAvailable() == available)
            .collect(Collectors.toList());
    }

    // ===== Tests =====

    /** getById should throw when the id doesn’t exist. */
    @Test
    void getById_notFound_throws() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> productService.getById(999L));
    }

    /** update should throw when the id doesn’t exist. */
    @Test
    void update_notFound_throws() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class,
            () -> productService.update(999L, new ProductDTO(null, "X", 1.0, "Cat", true)));
    }

    /** delete should throw when the id doesn’t exist. */
    @Test
    void delete_notFound_throws() {
        when(productRepository.existsById(999L)).thenReturn(false);
        assertThrows(NotFoundException.class, () -> productService.delete(999L));
    }

    /** create should ignore any incoming DTO id and persist with null id (DB generates it). */
    @Test
    void create_ignoresIncomingId_andPersists() {
        // If caller sends a DTO with id set, service should still create with null id
        ProductDTO incoming = new ProductDTO(111L, "New", 9.99, "Accessories", true);

        // Capture entity passed into save
        final Product[] savedHolder = new Product[1];
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> {
            Product ent = inv.getArgument(0, Product.class);
            savedHolder[0] = ent;
            // simulate DB-generated id
            return new Product(123L, ent.getName(), ent.getPrice(), ent.getCategory(), ent.isAvailable());
        });

        ProductDTO created = productService.create(incoming);

        // the entity sent to repo must have null id (ignore incoming id)
        org.assertj.core.api.Assertions.assertThat(savedHolder[0].getId()).isNull();
        org.assertj.core.api.Assertions.assertThat(created.getId()).isEqualTo(123L);
        org.assertj.core.api.Assertions.assertThat(created.getName()).isEqualTo("New");
    }

    /** getAllProducts should return all rows and preserve category casing. */
    @Test
    void getAllProducts_returnsAllAndPreservesCategoryCase() {
        // Ensures mapping doesn’t change category casing and returns full list
        when(productRepository.findAll()).thenReturn(sampleProducts());

        List<ProductDTO> all = productService.getAllProducts();
        assertEquals(20, all.size());
        // spot check casing preserved
        ProductDTO p1 = all.stream().filter(d -> d.getId() == 1L).findFirst().orElseThrow();
        assertEquals("Electronics", p1.getCategory());
        ProductDTO p2 = all.stream().filter(d -> d.getId() == 2L).findFirst().orElseThrow();
        assertEquals("electronics", p2.getCategory());
    }

    /** getProductsByCategory should call repo with the raw string and preserve stored casing in DTOs. */
    @Test
    void getProductsByCategory_preservesOriginalCasingAndDelegates() {
        // Verifies repository is called and casing is preserved
        when(productRepository.findByCategory("  ELECTRONICS  "))
            .thenReturn(filterByCategory("  ELECTRONICS  "));

        List<ProductDTO> result = productService.getProductsByCategory("  ELECTRONICS  ");

        verify(productRepository).findByCategory("  ELECTRONICS  ");
        assertFalse(result.isEmpty());
        // both casings should show up as stored
        assertTrue(result.stream().anyMatch(d -> d.getCategory().equals("Electronics")));
        assertTrue(result.stream().anyMatch(d -> d.getCategory().equals("electronics")));
    }

    /** getProductsByCategory should return an empty list when repo finds nothing. */
    @Test
    void getProductsByCategory_returnsEmptyWhenRepoReturnsEmpty() {
        // Returns empty list when repo finds no matches
        when(productRepository.findByCategory(anyString())).thenReturn(Collections.emptyList());

        List<ProductDTO> result = productService.getProductsByCategory("NoSuchCategory");
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /** price range: swap min/max when reversed; inclusive bounds. */
    @Test
    void getProductsInPriceRange_inclusiveAndSwapsWhenMinGreaterThanMax() {
        // Swaps bounds if min > max and keeps inclusive behavior
        when(productRepository.findByPriceBetween(200.0, 500.0))
            .thenReturn(filterByPrice(500.0, 200.0)); // order doesn’t matter here

        List<ProductDTO> results = productService.getProductsInPriceRange(500.0, 200.0);

        verify(productRepository).findByPriceBetween(200.0, 500.0);
        assertFalse(results.isEmpty());
        assertTrue(results.stream().allMatch(d -> d.getPrice() >= 200.0 && d.getPrice() <= 500.0));
    }

    /** price range: single-point (min==max) should behave like equality. */
    @Test
    void getProductsInPriceRange_singlePointBoundaryIsInclusive() {
        // min == max behaves like an equality filter
        when(productRepository.findByPriceBetween(150.0, 150.0))
            .thenReturn(filterByPrice(150.0, 150.0));

        List<ProductDTO> exact = productService.getProductsInPriceRange(150.0, 150.0);

        verify(productRepository).findByPriceBetween(150.0, 150.0);
        assertFalse(exact.isEmpty());
        assertTrue(exact.stream().allMatch(d -> d.getPrice() == 150.0));
    }

    /** price range: empty repo result should return empty list (not null). */
    @Test
    void getProductsInPriceRange_returnsEmptyWhenNoMatches() {
        // Empty list returned when no prices fall in range
        when(productRepository.findByPriceBetween(5000.0, 6000.0))
            .thenReturn(Collections.emptyList());

        List<ProductDTO> results = productService.getProductsInPriceRange(5000.0, 6000.0);
        assertNotNull(results);
        assertTrue(results.isEmpty());
    }

    /** availability: true and false paths return matching items only. */
    @Test
    void getProductsByAvailability_returnsTrueAndFalseSeparately() {
        // Ensures available/unavailable products are returned correctly
        when(productRepository.findByAvailable(true)).thenReturn(filterByAvailable(true));
        when(productRepository.findByAvailable(false)).thenReturn(filterByAvailable(false));

        List<ProductDTO> available = productService.getProductsByAvailability(true);
        assertFalse(available.isEmpty());
        assertTrue(available.stream().allMatch(ProductDTO::isAvailable));

        List<ProductDTO> unavailable = productService.getProductsByAvailability(false);
        assertFalse(unavailable.isEmpty());
        assertTrue(unavailable.stream().noneMatch(ProductDTO::isAvailable));
    }

    /** getAllProducts: empty repo result returns empty list (not null). */
    @Test
    void getAllProducts_returnsEmptyWhenRepoEmpty() {
        // Service should return an empty list (not null) when repo has no rows
        when(productRepository.findAll()).thenReturn(Collections.emptyList());

        List<ProductDTO> all = productService.getAllProducts();

        assertNotNull(all);
        assertTrue(all.isEmpty());
    }

    /** mapping: verify id/name/price/availability/category are copied correctly. */
    @Test
    void mapping_preservesIdNamePriceAndAvailability() {
        // Verify DTO mapping beyond category casing
        Product src = new Product(42L, "Widget", 12.34, "Gadgets", true);
        when(productRepository.findAll()).thenReturn(List.of(src));

        List<ProductDTO> all = productService.getAllProducts();
        assertEquals(1, all.size());

        ProductDTO dto = all.get(0);
        assertEquals(42L, dto.getId());
        assertEquals("Widget", dto.getName());
        assertEquals(12.34, dto.getPrice(), 1e-9);
        assertTrue(dto.isAvailable());
        assertEquals("Gadgets", dto.getCategory());
    }

    /** category forwarding: service should pass the exact input string to the repo (no pre-normalization). */
    @Test
    void getProductsByCategory_passesExactStringToRepository() {
        // Ensures service doesn’t pre-trim/normalize before calling repo
        String input = "  Home Appliances\t";
        when(productRepository.findByCategory(input)).thenReturn(filterByCategory(input));

        productService.getProductsByCategory(input);

        verify(productRepository, times(1)).findByCategory(input);
        verifyNoMoreInteractions(productRepository);
    }

    /** availability: empty repo result returns empty list (false-path variant). */
    @Test
    void getProductsByAvailability_returnsEmptyWhenRepoEmpty() {
        // Mirrors the positive path with an empty false-path
        when(productRepository.findByAvailable(false)).thenReturn(Collections.emptyList());

        List<ProductDTO> res = productService.getProductsByAvailability(false);

        assertNotNull(res);
        assertTrue(res.isEmpty());
    }

    /** price range: negative values are accepted and normalized. */
    @Test
    void getProductsInPriceRange_handlesNegativeValuesAndNormalizes() {
        // Negative values should be accepted and normalized
        when(productRepository.findByPriceBetween(-100.0, 50.0))
            .thenReturn(filterByPrice(-100.0, 50.0));

        List<ProductDTO> res = productService.getProductsInPriceRange(50.0, -100.0);

        verify(productRepository).findByPriceBetween(-100.0, 50.0);
        assertFalse(res.isEmpty());
        assertTrue(res.stream().allMatch(d -> d.getPrice() >= -100.0 && d.getPrice() <= 50.0));
    }

    /** getById: happy path returns a mapped DTO with the expected fields. */
    @Test
    void getById_success_returnsDto() {
        Product p = new Product(10L, "Mouse", 25.0, "Accessories", true);
        when(productRepository.findById(10L)).thenReturn(Optional.of(p));

        ProductDTO dto = productService.getById(10L);

        assertEquals(10L, dto.getId());
        assertEquals("Mouse", dto.getName());
        assertEquals(25.0, dto.getPrice(), 1e-9);
        assertEquals("Accessories", dto.getCategory());
        assertTrue(dto.isAvailable());
    }

    /** searchByName should delegate to repo and map results to DTOs. */
    @Test
    void searchByName_delegatesAndMaps() {
        when(productRepository.findByNameContainingIgnoreCase("lap"))
            .thenReturn(List.of(
                new Product(1L, "Laptop", 1500.0, "Electronics", true),
                new Product(2L, "Gaming Laptop", 2200.0, "Electronics", true)
            ));

        List<ProductDTO> res = productService.searchByName("lap");

        assertEquals(2, res.size());
        assertEquals("Laptop", res.get(0).getName());
        assertEquals("Gaming Laptop", res.get(1).getName());
    }

    /** update: happy path applies fields and persists changes. */
    @Test
    void update_success_appliesFieldsAndPersists() {
        Product existing = new Product(5L, "Old", 1.0, "OldCat", false);
        when(productRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0, Product.class));

        ProductDTO dto = new ProductDTO(null, "NewName", 99.5, "NewCat", true);
        ProductDTO updated = productService.update(5L, dto);

        assertEquals(5L, updated.getId());
        assertEquals("NewName", updated.getName());
        assertEquals(99.5, updated.getPrice(), 1e-9);
        assertEquals("NewCat", updated.getCategory());
        assertTrue(updated.isAvailable());
    }

    /** delete: happy path calls repository delete. */
    @Test
    void delete_success_callsRepositoryDelete() {
        when(productRepository.existsById(7L)).thenReturn(true);
        doNothing().when(productRepository).deleteById(7L);

        productService.delete(7L);

        verify(productRepository).deleteById(7L);
    }

    // /**
    //  * getById: when repo returns empty, service should throw
    //  * NotFoundException (false branch).
    //  */
    // @Test
    // void getById_notFound_throwsNotFoundException() {
    //     when(productRepository.findById(404L))
    //         .thenReturn(Optional.empty());

    //     assertThrows(
    //         NotFoundException.class,
    //         () -> productService.getById(404L)
    //     );
    // }

    // /**
    //  * update: when target id is missing, service should throw
    //  * NotFoundException (false branch).
    //  */
    // @Test
    // void update_notFound_throwsNotFoundException() {
    //     when(productRepository.findById(999L))
    //         .thenReturn(Optional.empty());

    //     var dto = new ProductDTO(null, "X", 1.0, "Y", true);
    //     assertThrows(
    //         NotFoundException.class,
    //         () -> productService.update(999L, dto)
    //     );
    // }

    // /**
    //  * delete: when id doesn't exist, service should throw
    //  * NotFoundException (false branch).
    //  */
    // @Test
    // void delete_notFound_throwsNotFoundException() {
    //     when(productRepository.existsById(12345L))
    //         .thenReturn(false);

    //     assertThrows(
    //         NotFoundException.class,
    //         () -> productService.delete(12345L)
    //     );
    // }
}
