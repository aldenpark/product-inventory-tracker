package com.access.productInventoryTracker.controller;

import com.access.productInventoryTracker.dto.ProductDTO;
import com.access.productInventoryTracker.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

import java.util.List;

/**
 * REST endpoints for managing and querying products.
 *
 * <p>Responses:</p>
 * <ul>
 *   <li>Single resource for GET /{id}, POST, PUT</li>
 *   <li>Array for list/filter/search endpoints</li>
 *   <li>204 No Content for DELETE</li>
 * </ul>
 */
@SuppressFBWarnings(
        value = "EI_EXPOSE_REP2",
        justification =
                "Controller keeps a reference to a Spring-managed service; "
                        + "no defensive copy is appropriate."
)
@Tag(name = "Products", description = "Browse and filter products")
@RestController
@RequestMapping("/products")
public class ProductsController {

    /** Service handling product operations. */
    private final ProductService productService;

    /**
     * Controller that serves product queries.
     *
     * @param service application service for product operations
     */
    public ProductsController(final ProductService service) {
        this.productService = service;
    }

    /**
     * Creates a new product.
     *
     * <p>Returns HTTP 201 Created with a Location header pointing to the new
     * resource.</p>
     *
     * @param dto the product data to create (validated)
     * @return the created product as JSON, including its generated id
     */
    @Operation(summary = "Create a new product")
    @PostMapping(
            consumes = "application/json",
            produces = "application/json"
    )
    public ResponseEntity<ProductDTO> create(
            @Valid @RequestBody final ProductDTO dto) {

        final ProductDTO created = productService.create(dto);

        final var location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    /**
     * Replaces an existing product's fields (PUT semantics).
     *
     * @param id  identifier of the product to update
     * @param dto new product data (validated)
     * @return the updated product as JSON
     */
    @Operation(summary = "Update an existing product (replace fields)")
    @PutMapping(
            path = "/{id}",
            consumes = "application/json",
            produces = "application/json"
    )
    public ProductDTO update(
            @PathVariable final Long id,
            @Valid @RequestBody final ProductDTO dto) {
        return productService.update(id, dto);
    }

    /**
     * Deletes a product by id.
     *
     * <p>Returns HTTP 204 No Content if the deletion succeeds.</p>
     *
     * @param id identifier of the product to delete
     * @return an empty 204 No Content response
     */
    @Operation(summary = "Delete a product by id")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable final Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Returns all products.
     *
     * @return list containing all products as DTOs
     */
    @Operation(summary = "List all products")
    @GetMapping
    public List<ProductDTO> all() {
        return productService.getAllProducts();
    }

    /**
     * Retrieves a single product by id.
     *
     * @param id identifier of the product
     * @return the product as JSON
     */
    @Operation(summary = "Get a single product by id")
    @GetMapping("/{id}")
    public ProductDTO getOne(@PathVariable final Long id) {
        return productService.getById(id);
    }

    /**
     * Returns products that match a category. Matching is case- and
     * whitespace-insensitive.
     *
     * @param category category name from the path (e.g., "Electronics"
     *                 or "  ELECTRONICS  ")
     * @return list of products in the given category
     */
    @Operation(summary = "List products by category")
    @GetMapping("/category/{category}")
    public List<ProductDTO> byCategory(
            @PathVariable final String category) {
        return productService.getProductsByCategory(category);
    }

    /**
     * Returns products within a price range (inclusive).
     * If {@code min} is greater than {@code max}, the service will
     * normalize (swap) the bounds.
     *
     * <p>Example: {@code /products/price?min=100&max=500}</p>
     *
     * @param min minimum price (inclusive)
     * @param max maximum price (inclusive)
     * @return list of products priced between {@code min} and {@code max}
     */
    @Operation(summary = "List products within a price range")
    @GetMapping("/price")
    public List<ProductDTO> byPriceRange(
            @RequestParam final double min,
            @RequestParam final double max) {
        return productService.getProductsInPriceRange(min, max);
    }

    /**
     * Returns products filtered by availability.
     *
     * <p>Example: {@code /products/availability?available=true}</p>
     *
     * @param available {@code true} for available products,
     *                  {@code false} for unavailable
     * @return list of products matching the availability flag
     */
    @Operation(summary = "List products by availability")
    @GetMapping("/availability")
    public List<ProductDTO> byAvailability(
            @RequestParam final boolean available) {
        return productService.getProductsByAvailability(available);
    }

    /**
     * HTTP GET endpoint to search products by name.
     *
     * <p>Example: <code>/products/search?name=lap</code> returns all products
     * whose names contain "lap" (e.g. "Laptop"), ignoring case.</p>
     *
     * @param name substring of the product name to search for
     * @return list of matching products as JSON
     */
    @Operation(summary = "Search products by name (case-insensitive)")
    @GetMapping("/search")
    public List<ProductDTO> search(@RequestParam final String name) {
        return productService.searchByName(name);
    }
}
