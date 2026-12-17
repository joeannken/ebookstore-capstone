package com.bookstore.controller;

import com.bookstore.dto.OrderDtos.FiltersResponse;
import com.bookstore.entity.Product;
import com.bookstore.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /** GET /api/products?category=&brand=&q= */
    @GetMapping
    public List<Product> list(@RequestParam(required = false) String category,
                              @RequestParam(required = false) String brand,
                              @RequestParam(required = false) String q) {
        return productService.search(category, brand, q);
    }

    /** GET /api/products/filters (declared before /{productId} so "filters" is not read as an ID) */
    @GetMapping("/filters")
    public FiltersResponse filters() {
        return productService.getFilters();
    }

    /** GET /api/products/{productId} */
    @GetMapping("/{productId}")
    public Product get(@PathVariable Long productId) {
        return productService.getById(productId);
    }
}
