package com.bookstore.service;

import com.bookstore.dto.OrderDtos.FiltersResponse;
import com.bookstore.entity.Product;
import com.bookstore.exception.NotFoundException;
import com.bookstore.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> search(String category, String brand, String q) {
        return productRepository.search(blankToNull(category), blankToNull(brand), blankToNull(q));
    }

    public Product getById(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new NotFoundException("Product not found: " + productId));
    }

    public FiltersResponse getFilters() {
        return new FiltersResponse(productRepository.findCategories(), productRepository.findBrands());
    }

    private String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
