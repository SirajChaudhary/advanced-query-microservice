package com.example.advancedquery.service.impl;

import com.example.advancedquery.dto.ProductRequest;
import com.example.advancedquery.dto.ProductResponse;
import com.example.advancedquery.entity.Category;
import com.example.advancedquery.entity.Product;
import com.example.advancedquery.exception.ResourceNotFoundException;
import com.example.advancedquery.repository.CategoryRepository;
import com.example.advancedquery.repository.ProductRepository;
import com.example.advancedquery.service.ProductService;
import jakarta.persistence.criteria.Join;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/*
=====================================================
SERVICE IMPLEMENTATION: PRODUCT SERVICE IMPL
=====================================================

Description:
- Contains business logic for Product operations
- Handles DTO ↔ Entity mapping, pagination, and dynamic queries
- Interacts with repository layer

=====================================================
*/
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    // Mapping: Request DTO → Entity (handles category relationships)
    private Product mapToEntity(ProductRequest request) {

        Product product = Product.builder()
                .name(request.name())
                .price(request.price())
                .build();

        List<Category> categories = categoryRepository.findAllById(request.categoryIds());

        // Validate all category IDs exist
        if (categories.size() != request.categoryIds().size()) {
            throw new RuntimeException("Invalid category IDs provided");
        }

        product.setCategories(categories);

        return product;
    }

    // Mapping: Entity → Response DTO
    private ProductResponse mapToResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getCategories()
                        .stream()
                        .map(Category::getName)
                        .toList()
        );
    }

    @Override
    public ProductResponse createProduct(ProductRequest product) {
        Product saved = productRepository.save(mapToEntity(product));
        return mapToResponse(saved);
    }

    @Override
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<ProductResponse> searchProducts(String keyword) {
        return productRepository.findByNameContainingIgnoreCase(keyword)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<ProductResponse> getProductsByPriceRange(BigDecimal min, BigDecimal max) {
        return productRepository.findByPriceBetween(min, max)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public Page<ProductResponse> getProductsPaginated(BigDecimal price, int page, int size, String[] sort) {
        Sort sorting = Sort.by(Sort.Order.by(sort[0]).with(Sort.Direction.fromString(sort[1])));
        Pageable pageable = PageRequest.of(page, size, sorting);

        return productRepository.findByPriceGreaterThan(price, pageable)
                .map(this::mapToResponse);
    }

    @Override
    public List<ProductResponse> getProductsByCategory(String category) {
        return productRepository.findByCategoryName(category)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<Object[]> countProductsByCategory() {
        return productRepository.countProductsByCategory();
    }

    @Override
    public List<ProductResponse> getTopExpensiveProducts(int limit) {
        return productRepository.findTopExpensiveProducts(limit)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<ProductResponse> getTopSellingProducts(int limit) {
        return productRepository.findTopSellingProducts(limit)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<String> getProductCategories(Long productId) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productId));

        return product.getCategories()
                .stream()
                .map(Category::getName)
                .toList();
    }

    @Override
    public Page<ProductResponse> searchAdvanced(
            String keyword,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String category,
            int page,
            int size,
            String[] sort
    ) {

        Sort sorting = Sort.by(Sort.Order.by(sort[0]).with(Sort.Direction.fromString(sort[1])));
        Pageable pageable = PageRequest.of(page, size, sorting);

        // Dynamic query using Specification (optional filters)
        Specification<Product> spec = (root, query, cb) -> cb.conjunction();

        if (keyword != null && !keyword.isBlank()) {
            spec = spec.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("name")), "%" + keyword.toLowerCase() + "%"));
        }

        if (minPrice != null) {
            spec = spec.and((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.get("price"), minPrice));
        }

        if (maxPrice != null) {
            spec = spec.and((root, query, cb) ->
                    cb.lessThanOrEqualTo(root.get("price"), maxPrice));
        }

        if (category != null && !category.isBlank()) {
            spec = spec.and((root, query, cb) -> {
                Join<Product, Category> join = root.join("categories");
                return cb.equal(join.get("name"), category);
            });
        }

        return productRepository.findAll(spec, pageable)
                .map(this::mapToResponse);
    }
}