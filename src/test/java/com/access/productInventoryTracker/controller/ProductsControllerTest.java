package com.access.productInventoryTracker.controller;

import com.access.productInventoryTracker.dto.ProductDTO;
import com.access.productInventoryTracker.repository.ProductRepository;
import com.access.productInventoryTracker.service.ProductService;
import com.access.productInventoryTracker.web.NotFoundException;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willDoNothing;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Minimal controller-level smoke tests for {@link ProductsController}.
 * Verifies routing, status codes, param binding, and basic JSON shape.
 * Business behavior (filtering/sorting) is covered in @SpringBootTest E2E tests.
 */
@WebMvcTest(ProductsController.class)
class ProductsControllerTest {

    @Autowired private MockMvc mvc;

    @MockBean private ProductService productService;
    
    @Mock private ProductRepository productRepository;

    private List<ProductDTO> sampleDtos() {
        return List.of(
            new ProductDTO(1L, "Laptop", 1500.0, "Electronics", true),
            new ProductDTO(2L, "Smartphone", 800.0, "Electronics", false)
        );
    }

    // /**
    //  * When the "available" request parameter cannot be converted to boolean,
    //  * Spring raises a type-mismatch exception. Verify that the global advice
    //  * maps this to HTTP 400 with a JSON error payload.
    //  */
    // @Test
    // void getByAvailability_invalidParam_returnsBadRequestWithJsonError() throws Exception {
    //     // Pass a non-boolean value to trigger MethodArgumentTypeMismatchException
    //     mvc.perform(get("/products/availability").param("available", "notabool"))
    //     .andExpect(status().isBadRequest())
    //     // If your advice returns a JSON error object, assert a couple of fields:
    //     .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
    //     .andExpect(jsonPath("$.error").exists());
    // }

    // /**
    //  * When a product is not found, the service throws NotFoundException.
    //  * Verify the global advice maps this to 404 with the expected JSON
    //  * payload shape: {"message": "...", "error": "not_found"}.
    //  */
    // @Test
    // void getProduct_notFound_returns404WithJsonError() throws Exception {
    //     when(productService.getById(999L))
    //             .thenThrow(new NotFoundException("Product not found"));

    //     mvc.perform(get("/products/999"))
    //         .andExpect(status().isNotFound())
    //         .andExpect(content()
    //             .contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
    //         .andExpect(jsonPath("$.error").value("not_found"))
    //         .andExpect(jsonPath("$.message").value("Product not found"));
    // }

    // /**
    //  * When the "id" path variable cannot be converted to Long, Spring raises
    //  * a type-mismatch. Verify the global advice maps this to HTTP 400 with
    //  * a JSON error payload.
    //  */
    // @Test
    // void getById_invalidPathVariable_returns400WithJsonError() throws Exception {
    //     mvc.perform(get("/products/notanumber"))
    //         .andExpect(status().isBadRequest())
    //         .andExpect(content()
    //             .contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
    //         .andExpect(jsonPath("$.error").exists());
    // }

    /**
     * POST /products with valid input should return 201 Created,
     * a Location header, and the created product in JSON.
     */
    @Test
    void create_returns201AndLocationHeader() throws Exception {
        var incoming = """
            {"name":"New Item","price":99.0,"category":"Accessories","available":true}
        """;

        // Mock service to return a created DTO with id
        given(productService.create(any())).willReturn(
            new ProductDTO(999L, "New Item", 99.0, "Accessories", true)
        );

        mvc.perform(post("/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(incoming)
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isCreated())
        .andExpect(header().exists("Location"))
        .andExpect(jsonPath("$.id").value(999))
        .andExpect(jsonPath("$.name").value("New Item"));
    }

    /**
     * DELETE /products/{id} should return 204 No Content on success.
     */
    @Test
    void delete_returns204() throws Exception {
        willDoNothing().given(productService).delete(123L);

        mvc.perform(delete("/products/123"))
        .andExpect(status().isNoContent());
    }

    /**
     * GET /products/{id} should return 200 OK and the product JSON when found.
     */
    @Test
    void getById_returnsOk() throws Exception {
        given(productService.getById(123L))
                .willReturn(new ProductDTO(123L, "Laptop", 1500.0, "Electronics", true));

        mvc.perform(get("/products/123").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(123))
        .andExpect(jsonPath("$.name").value("Laptop"));
    }

    /**
     * GET /products/{id} should return 404 when the product does not exist.
     */
    @Test
    void getById_notFound_returns404() throws Exception {
        given(productService.getById(999L))
                .willThrow(new NotFoundException("Product id 999 not found"));

        mvc.perform(get("/products/999").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isNotFound());
    }

    /**
     * PUT /products/{id} with valid input should update and return 200 OK.
     */
    @Test
    void update_returnsOk() throws Exception {
        String body = """
        {"name":"Updated","price":199.0,"category":"Accessories","available":false}
        """;
        given(productService.update(eq(123L), any()))
                .willReturn(new ProductDTO(123L, "Updated", 199.0, "Accessories", false));

        mvc.perform(put("/products/123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(123))
        .andExpect(jsonPath("$.name").value("Updated"))
        .andExpect(jsonPath("$.available").value(false));
    }

    /**
     * PUT /products/{id} should return 404 if the product does not exist.
     */
    @Test
    void update_notFound_returns404() throws Exception {
        String body = """
        {"name":"Updated","price":199.0,"category":"Accessories","available":true}
        """;
        given(productService.update(eq(999L), any()))
                .willThrow(new NotFoundException("Product id 999 not found"));

        mvc.perform(put("/products/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
        .andExpect(status().isNotFound());
    }

    /**
     * POST /products with invalid input should return 400 Bad Request.
     */
    @Test
    void create_validationError_returns400() throws Exception {
        // assuming @NotBlank on name/category and @Min(0) on price
        String invalid = """
        {"name":"","price":-1,"category":"","available":true}
        """;

        mvc.perform(post("/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalid))
        .andExpect(status().isBadRequest());
    }

    /**
     * DELETE /products/{id} should return 404 if the product does not exist.
     */
    @Test
    void delete_notFound_returns404() throws Exception {
        willThrow(new NotFoundException("Product id 999 not found"))
                .given(productService).delete(999L);

        mvc.perform(delete("/products/999"))
        .andExpect(status().isNotFound());
    }

    /**
     * GET /products should return 200 OK and a JSON array.
     */
    @Test
    void getAll_returnsOkAndJsonArray() throws Exception {
        given(productService.getAllProducts()).willReturn(sampleDtos());

        mvc.perform(get("/products").accept(MediaType.APPLICATION_JSON))
           .andExpect(status().isOk())
           .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
           .andExpect(jsonPath("$").isArray());
    }

    /**
     * GET /products/category/{category} should return a JSON array of products.
     */
    @Test
    void getByCategory_returnsOkAndJsonArray() throws Exception {
        given(productService.getProductsByCategory(anyString())).willReturn(sampleDtos());

        mvc.perform(get("/products/category/Electronics").accept(MediaType.APPLICATION_JSON))
           .andExpect(status().isOk())
           .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
           .andExpect(jsonPath("$").isArray());
    }

    /**
     * GET /products/price?min&max should return a JSON array of products in range.
     */
    @Test
    void getByPriceRange_returnsOkAndJsonArray() throws Exception {
        given(productService.getProductsInPriceRange(anyDouble(), anyDouble())).willReturn(sampleDtos());

        mvc.perform(get("/products/price")
                .param("min", "100")
                .param("max", "1000")
                .accept(MediaType.APPLICATION_JSON))
           .andExpect(status().isOk())
           .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
           .andExpect(jsonPath("$").isArray());
    }

    /**
     * GET /products/price missing min or max param should return 400.
     */
    @Test
    void getByPriceRange_missingParams_returnsBadRequest() throws Exception {
        // Missing either min or max should 400 (MVC binding)
        mvc.perform(get("/products/price").param("min", "100"))
           .andExpect(status().isBadRequest());

        mvc.perform(get("/products/price").param("max", "1000"))
           .andExpect(status().isBadRequest());
    }

    /**
     * GET /products/availability without the required param should return 400.
     */
    @Test
    void getByAvailability_missingParam_returnsBadRequest() throws Exception {
        // Missing required 'available' param should 400
        mvc.perform(get("/products/availability"))
           .andExpect(status().isBadRequest());
    }

    /**
     * GET /products/search?name=... should return 200 and matching products.
     */
    @Test
    void searchByName_returnsOkAndMatchesSubstring() throws Exception {
        // mock a couple of results from service
        given(productService.searchByName(anyString())).willReturn(List.of(
            new ProductDTO(1L, "Laptop", 1500.0, "Electronics", true),
            new ProductDTO(2L, "Gaming Laptop", 2200.0, "Electronics", true)
        ));

        mvc.perform(get("/products/search")
                .param("name", "lap")
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$[0].name").value("Laptop"))
        .andExpect(jsonPath("$[1].name").value("Gaming Laptop"));
    }

    /**
     * GET /products/search?name=... should return 200 and empty array if none found.
     */
    @Test
    void searchByName_returnsOkAndEmptyArrayWhenNoMatches() throws Exception {
        // mock empty results
        given(productService.searchByName(anyString())).willReturn(List.of());

        mvc.perform(get("/products/search")
                .param("name", "zzz")
                .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$").isArray())
        .andExpect(jsonPath("$.length()").value(0));
    }
}
