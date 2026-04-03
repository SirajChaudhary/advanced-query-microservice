package com.example.advancedquery.repository;

import com.example.advancedquery.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

/*
=====================================================
REPOSITORY: PRODUCT REPOSITORY
=====================================================

Concepts Covered:
- Derived Queries
- Joins
- Aggregations
- Pagination
- Native Queries

=====================================================
*/
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product>  {

    /*
    =====================================================
    DERIVED QUERY: SEARCH (LIKE)
    =====================================================

    Description:
    - Searches products by name using partial match

    SQL:
    SELECT * FROM products
    WHERE LOWER(name) LIKE '%keyword%'

    Behavior:
    - Case-insensitive search
    - Matches partial values

    =====================================================
    */
    List<Product> findByNameContainingIgnoreCase(String name);


    /*
    =====================================================
    DERIVED QUERY: PRICE RANGE
    =====================================================

    Description:
    - Fetches products within given price range

    SQL:
    SELECT * FROM products
    WHERE price BETWEEN ? AND ?

    =====================================================
    */
    List<Product> findByPriceBetween(BigDecimal min, BigDecimal max);


    /*
    =====================================================
    PAGINATION + SORTING
    =====================================================

    Description:
    - Fetches products above a given price with pagination and sorting

    SQL:
    SELECT * FROM products
    WHERE price > ?
    ORDER BY ...
    LIMIT ? OFFSET ?

    Behavior:
    - Efficient for large datasets

    =====================================================
    */
    Page<Product> findByPriceGreaterThan(BigDecimal price, Pageable pageable);


    /*
    =====================================================
    JPQL JOIN QUERY (PRODUCT ↔ CATEGORY)
    =====================================================

    Description:
    - Fetches products belonging to a specific category

    SQL:
    SELECT p.*
    FROM products p
    JOIN product_categories pc ON p.id = pc.product_id
    JOIN categories c ON pc.category_id = c.id
    WHERE c.name = ?

    Behavior:
    - Uses entity relationship mapping

    =====================================================
    */
    @Query("SELECT p FROM Product p JOIN p.categories c WHERE c.name = :categoryName")
    List<Product> findByCategoryName(@Param("categoryName") String categoryName);


    /*
    =====================================================
    AGGREGATION (GROUP BY)
    =====================================================

    Description:
    - Counts number of products per category

    SQL:
    SELECT c.name, COUNT(p.id)
    FROM products p
    JOIN product_categories pc ON p.id = pc.product_id
    JOIN categories c ON pc.category_id = c.id
    GROUP BY c.name

    =====================================================
    */
    @Query("SELECT c.name, COUNT(p) FROM Product p JOIN p.categories c GROUP BY c.name")
    List<Object[]> countProductsByCategory();


    /*
    =====================================================
    NATIVE QUERY: TOP EXPENSIVE PRODUCTS
    =====================================================

    Description:
    - Fetches top N expensive products

    SQL:
    SELECT * FROM products
    ORDER BY price DESC
    LIMIT ?

    =====================================================
    */
    @Query(value = """
            SELECT * FROM products
            ORDER BY price DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<Product> findTopExpensiveProducts(@Param("limit") int limit);


    /*
    =====================================================
    NATIVE QUERY WITH JOIN (TOP SELLING PRODUCTS)
    =====================================================

    Description:
    - Fetches top selling products based on order count

    SQL:
    SELECT p.*
    FROM products p
    JOIN order_products op ON p.id = op.product_id
    GROUP BY p.id
    ORDER BY COUNT(op.product_id) DESC
    LIMIT ?

    Behavior:
    - Ranks products based on number of orders

    =====================================================
    */
    @Query(value = """
            SELECT p.*
            FROM products p
            JOIN order_products op ON p.id = op.product_id
            GROUP BY p.id
            ORDER BY COUNT(op.product_id) DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<Product> findTopSellingProducts(@Param("limit") int limit);
}