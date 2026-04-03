package com.example.advancedquery.service;

import com.example.advancedquery.dto.ProductRequest;
import com.example.advancedquery.dto.ProductResponse;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.util.List;

/*
=====================================================
SERVICE: PRODUCT SERVICE
=====================================================
*/
public interface ProductService {

    ProductResponse createProduct(ProductRequest product);

    List<ProductResponse> getAllProducts();

    List<ProductResponse> searchProducts(String keyword);

    List<ProductResponse> getProductsByPriceRange(BigDecimal min, BigDecimal max);

    Page<ProductResponse> getProductsPaginated(BigDecimal price, int page, int size, String[] sort);

    List<ProductResponse> getProductsByCategory(String category);

    List<Object[]> countProductsByCategory();

    List<ProductResponse> getTopExpensiveProducts(int limit);

    List<ProductResponse> getTopSellingProducts(int limit);

    List<String> getProductCategories(Long productId);

    Page<ProductResponse> searchAdvanced(
            String keyword,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String category,
            int page,
            int size,
            String[] sort
    );
}