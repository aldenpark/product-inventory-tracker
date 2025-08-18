package com.access.productInventoryTracker.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Home endpoint that confirms the API is running.
 */
@RestController
public class HomeController {

    /**
     * Health/info endpoint for the root path.
     *
     * @return a HTML snippet with a link to the products API
     */
    @GetMapping("/")
    public String home() {
        return """
            <h2>Product Inventory Tracker API is running</h2>

            <p><a href="/h2-console">h2-console</a><br>
            JDBC URL: jdbc:h2:mem:testdb<br>
            User Name: sa<br>
            Password: (leave empty)
            </p>
            <p><a href="/swagger-ui.html">Swagger UI</a></p>
            <p><a href="/v3/api-docs">OpenAPI JSON</a></p>
            <p><a href="/products">Get Products</a></p>
            """;
    }
}
