package com.example.advancedquery.controller;

import com.example.advancedquery.dto.ProductRequest;
import com.example.advancedquery.dto.ProductResponse;
import com.example.advancedquery.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/*
=====================================================
CONTROLLER: PRODUCT CONTROLLER
=====================================================

Description:
- Demonstrates real-world query patterns for Product APIs
- Covers search, filtering, pagination, joins, aggregation, and advanced queries
- Each API represents a common production use case

=====================================================
*/
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /*
    =====================================================
    DEMONSTRATE: CRUD - CREATE PRODUCT
    =====================================================

    Description:
    - Creates a new product in the database

    Example:
    POST /api/v1/products

    SQL:
    INSERT INTO products (...)

    Behavior:
    - Validates request using @Valid
    - Saves product entity

    Use Case:
    - Product onboarding
    - Admin product creation

    =====================================================
    */
    @PostMapping
    public ProductResponse createProduct(@Valid @RequestBody ProductRequest product) {
        return productService.createProduct(product);
    }


    /*
    =====================================================
    DEMONSTRATE: CRUD - FETCH ALL PRODUCTS
    =====================================================

    Description:
    - Retrieves all products from database

    Example:
    GET /api/v1/products

    SQL:
    SELECT * FROM products

    Behavior:
    - Returns full product list

    Use Case:
    - Product listing
    - Admin dashboards

    =====================================================
    */
    @GetMapping
    public List<ProductResponse> getAllProducts() {
        return productService.getAllProducts();
    }


    /*
    =====================================================
    DEMONSTRATE: SEARCH (LIKE QUERY)
    =====================================================

    Description:
    - Searches products using partial keyword match

    What is LIKE Query?
    - Used for pattern matching
    - Supports partial search using % wildcard

    How we achieve it:
    - Using LIKE with LOWER() for case-insensitive search

    Example:
    GET /api/v1/products/search?keyword=phone

    SQL:
    SELECT * FROM products
    WHERE LOWER(name) LIKE '%phone%'

    Behavior:
    - Matches partial names
    - Case-insensitive

    Use Case:
    - Search bar
    - Auto-suggestions

    =====================================================
    */
    @GetMapping("/search")
    public List<ProductResponse> searchProducts(@RequestParam String keyword) {
        return productService.searchProducts(keyword);
    }


    /*
    =====================================================
    DEMONSTRATE: FILTERING (PRICE RANGE)
    =====================================================

    Description:
    - Fetches products within a given price range

    How it works:
    - Uses comparison operators (>= and <=)

    Example:
    GET /api/v1/products/price-range?min=100&max=1000

    SQL:
    SELECT * FROM products
    WHERE price BETWEEN 100 AND 1000

    Behavior:
    - Filters based on price boundaries

    Use Case:
    - E-commerce filters
    - Budget-based search

    =====================================================
    */
    @GetMapping("/price-range")
    public List<ProductResponse> getProductsByPriceRange(
            @RequestParam BigDecimal min,
            @RequestParam BigDecimal max
    ) {
        return productService.getProductsByPriceRange(min, max);
    }


    /*
    =====================================================
    DEMONSTRATE: PAGINATION + SORTING
    =====================================================

    Description:
    - Retrieves products with pagination and sorting

    What is Pagination?
    - Limits number of records returned

    What is Sorting?
    - Orders data based on a field

    Example:
    GET /api/v1/products/paginated?price=100&page=0&size=5&sort=price,desc

    Meaning:
    - page=0 → first page
    - size=5 → 5 records per page
    - sort=price,desc → sort by price descending

    SQL Equivalent:
    SELECT * FROM products
    WHERE price > 100
    ORDER BY price DESC
    LIMIT 5 OFFSET 0

    Behavior:
    - Efficient for large datasets

    Use Case:
    - Product listing pages
    - Infinite scroll APIs

    =====================================================
    */
    @GetMapping("/paginated")
    public Page<ProductResponse> getProductsPaginated(
            @RequestParam BigDecimal price,
            @RequestParam int page,
            @RequestParam int size,
            @RequestParam(defaultValue = "id,asc") String[] sort
    ) {
        return productService.getProductsPaginated(price, page, size, sort);
    }


    /*
    =====================================================
    DEMONSTRATE: JOIN QUERY (PRODUCT ↔ CATEGORY)
    =====================================================

    Description:
    - Fetches products belonging to a specific category

    What is JOIN?
    - Combines data from multiple tables

    How we achieve it:
    - Join products with categories via mapping

    Example:
    GET /api/v1/products/by-category?category=Electronics

    SQL:
    SELECT p.*
    FROM products p
    JOIN product_categories pc ON p.id = pc.product_id
    JOIN categories c ON pc.category_id = c.id
    WHERE c.name = 'Electronics'

    Behavior:
    - Filters products by category

    Use Case:
    - Category browsing
    - Product filtering

    =====================================================
    */
    @GetMapping("/by-category")
    public List<ProductResponse> getProductsByCategory(@RequestParam String category) {
        return productService.getProductsByCategory(category);
    }


    /*
    =====================================================
    DEMONSTRATE: AGGREGATION (GROUP BY)
    =====================================================

    Description:
    - Counts number of products grouped by category

    What is GROUP BY?
    - Groups records and applies aggregation

    Example:
    GET /api/v1/products/count-by-category

    SQL:
    SELECT c.name, COUNT(p.id)
    FROM products p
    JOIN product_categories pc ON p.id = pc.product_id
    JOIN categories c ON pc.category_id = c.id
    GROUP BY c.name

    Behavior:
    - Returns category-wise counts

    Use Case:
    - Analytics dashboards
    - Inventory insights

    =====================================================
    */
    @GetMapping("/count-by-category")
    public List<Object[]> countProductsByCategory() {
        return productService.countProductsByCategory();
    }


    /*
    =====================================================
    DEMONSTRATE: NATIVE QUERY (TOP EXPENSIVE)
    =====================================================

    Description:
    - Fetches top expensive products

    What is Native Query?
    - Direct SQL execution

    Example:
    GET /api/v1/products/top-expensive?limit=5

    SQL:
    SELECT * FROM products
    ORDER BY price DESC
    LIMIT 5

    Behavior:
    - Returns top N products

    Use Case:
    - Featured products
    - Premium listings

    =====================================================
    */
    @GetMapping("/top-expensive")
    public List<ProductResponse> getTopExpensiveProducts(@RequestParam int limit) {
        return productService.getTopExpensiveProducts(limit);
    }


    /*
    =====================================================
    DEMONSTRATE: NATIVE QUERY WITH JOIN (TOP SELLING)
    =====================================================

    Description:
    - Fetches top selling products based on order count

    How it works:
    - Joins orders and products
    - Counts number of occurrences

    Example:
    GET /api/v1/products/top-selling?limit=5

    SQL:
    SELECT p.*, COUNT(o.id)
    FROM products p
    JOIN order_products op ON p.id = op.product_id
    JOIN orders o ON op.order_id = o.id
    GROUP BY p.id
    ORDER BY COUNT(o.id) DESC
    LIMIT 5

    Behavior:
    - Ranks products based on sales

    Use Case:
    - Best sellers
    - Trending products

    =====================================================
    */
    @GetMapping("/top-selling")
    public List<ProductResponse> getTopSellingProducts(@RequestParam int limit) {
        return productService.getTopSellingProducts(limit);
    }


    /*
    =====================================================
    DEMONSTRATE: MANY-TO-MANY RELATIONSHIP (PRODUCT ↔ CATEGORY)
    =====================================================

    Description:
    - Fetches categories associated with a product

    What is Many-to-Many?
    - Multiple products can belong to multiple categories

    How we achieve it:
    - Using join table (product_categories)

    Example:
    GET /api/v1/products/1/categories

    SQL:
    SELECT c.name
    FROM categories c
    JOIN product_categories pc ON c.id = pc.category_id
    WHERE pc.product_id = 1

    Behavior:
    - Returns list of category names

    Use Case:
    - Product detail page
    - Category tagging

    =====================================================
    */
    @GetMapping("/{id}/categories")
    public List<String> getProductCategories(@PathVariable Long id) {
        return productService.getProductCategories(id);
    }


    /*
    =====================================================
    DEMONSTRATE: ADVANCED SEARCH (REAL-WORLD API)
    =====================================================

    Description:
    - Combines search, filtering, pagination, and sorting

    What makes it Advanced?
    - Dynamic query building based on optional parameters

    How we achieve it:
    - Using JPA Specification (Criteria API)
    - Combine predicates dynamically

    Example:
    GET /api/v1/products/search-advanced?
    keyword=phone&minPrice=1000&maxPrice=50000&category=Electronics&page=0&size=10&sort=price,desc

    Behavior:
    - Applies only provided filters
    - Builds query dynamically

    SQL (conceptual):
    SELECT *
    FROM products p
    JOIN categories c ON ...
    WHERE name LIKE '%phone%'
    AND price BETWEEN 1000 AND 50000
    AND category = 'Electronics'
    ORDER BY price DESC
    LIMIT 10 OFFSET 0

    Use Case:
    - Real-world product search APIs
    - E-commerce filtering systems

    =====================================================
    */
    @GetMapping("/search-advanced")
    public Page<ProductResponse> searchAdvanced(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String category,
            @RequestParam int page,
            @RequestParam int size,
            @RequestParam(defaultValue = "id,asc") String[] sort
    ) {
        return productService.searchAdvanced(keyword, minPrice, maxPrice, category, page, size, sort);
    }
}