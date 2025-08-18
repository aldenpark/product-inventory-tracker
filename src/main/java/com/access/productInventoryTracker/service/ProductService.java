package com.access.productInventoryTracker.service;

import com.access.productInventoryTracker.dto.ProductDTO;
import com.access.productInventoryTracker.model.Product;
import com.access.productInventoryTracker.repository.ProductRepository;
import com.access.productInventoryTracker.web.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Application service for product queries.
 * <p>
 * Converts entities to DTOs and coordinates repository calls.
 */
@Service
public class ProductService {

    /**
     * Repository interface for accessing and persisting products.
     */
    private final ProductRepository productRepository;

    /**
     * Creates a product service backed by the given repository.
     *
     * @param repository data access component for products
     */
    public ProductService(final ProductRepository repository) {
        this.productRepository = repository;
    }

    /**
     * Retrieves a single product by its id.
     *
     * @param id identifier of the product
     * @return the product as a DTO
     * @throws NotFoundException if the product does not exist
     */
    @Transactional(readOnly = true)
    public ProductDTO getById(final Long id) {
        Product p = productRepository.findById(id)
            .orElseThrow(() ->
                new NotFoundException("Product id " + id + " not found")
            );
        return convertToDTO(p);
    }

    /**
     * Creates and persists a new {@link Product} from the given DTO.
     * <p>
     * The {@code id} field of the DTO must be {@code null}, as the database
     * will generate the identifier automatically.
     * </p>
     *
     * @param dto the product data to create (must have a null id)
     * @return the persisted product as a DTO, including the generated id
     */
    @Transactional
    public ProductDTO create(final ProductDTO dto) {
        Product saved = productRepository.save(new Product(
            null,
            dto.getName(),
            dto.getPrice(),
            dto.getCategory(),
            dto.isAvailable()
        ));
        return convertToDTO(saved);
    }

    /**
     * Replaces all fields of an existing product with the given DTO
     * (PUT semantics).
     *
     * @param id  identifier of the product to update
     * @param dto new product data
     * @return the updated product as a DTO
     * @throws NotFoundException if the product does not exist
     */
    @Transactional
    public ProductDTO update(final Long id, final ProductDTO dto) {
        Product existing = productRepository.findById(id)
            .orElseThrow(() ->
                new NotFoundException("Product id " + id + " not found")
            );

        existing.setName(dto.getName());
        existing.setPrice(dto.getPrice());
        existing.setCategory(dto.getCategory());
        existing.setAvailable(dto.isAvailable());

        Product saved = productRepository.save(existing);
        return convertToDTO(saved);
    }

    /**
     * Deletes a product by its id.
     *
     * @param id identifier of the product to delete
     * @throws NotFoundException if the product does not exist
     */
    @Transactional
    public void delete(final Long id) {
        if (!productRepository.existsById(id)) {
            throw new NotFoundException(
                "Product id " + id + " not found"
            );
        }
        productRepository.deleteById(id);
    }

    /**
     * Converts a {@link Product} entity to a {@link ProductDTO}.
     * Preserves the original category casing.
     *
     * @param product source entity
     * @return DTO projection of the product
     */
    private ProductDTO convertToDTO(final Product product) {
        return new ProductDTO(
            product.getId(),
            product.getName(),
            product.getPrice(),
            product.getCategory(),
            product.isAvailable()
        );
    }

    /**
     * Retrieves all products.
     *
     * @return list of all products as DTOs
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    /**
     * Retrieves products that match the given category.
     * Matching is case- and whitespace-insensitive (handled by the repository),
     * while the DTO preserves the stored category casing.
     *
     * @param category category name to filter on (e.g., "  ELECTRONICS  ")
     * @return list of products in the category
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsByCategory(final String category) {
        return productRepository.findByCategory(category).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    /**
     * Retrieves products within the given price range (inclusive).
     * If {@code min} is greater than {@code max}, the bounds are normalized.
     *
     * @param min minimum price (inclusive)
     * @param max maximum price (inclusive)
     * @return list of products priced within {@code [min, max]}
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsInPriceRange(
        final double min,
        final double max
    ) {
        double lo = Math.min(min, max);
        double hi = Math.max(min, max);
        return productRepository.findByPriceBetween(lo, hi).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    /**
     * Retrieves products by availability.
     *
     * @param available {@code true} for available items,
     *                  {@code false} otherwise
     * @return list of products matching the availability flag
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsByAvailability(
        final boolean available
    ) {
        return productRepository.findByAvailable(available).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    /**
     * Searches for products by a case-insensitive substring match on the name.
     *
     * <p>This delegates to
     * {@link ProductRepository#findByNameContainingIgnoreCase(String)}
     * and converts results into {@link ProductDTO} objects.</p>
     *
     * @param namePart partial name or substring to search for
     * @return list of matching products as DTOs
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> searchByName(final String namePart) {
        return productRepository
            .findByNameContainingIgnoreCase(namePart)
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

}
