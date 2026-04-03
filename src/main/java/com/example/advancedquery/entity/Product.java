package com.example.advancedquery.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/*
=====================================================
ENTITY: PRODUCT
=====================================================

Description:
- Represents a product in the system
- Central entity linked with Orders and Categories

Concepts:
- Many-to-Many (Product ↔ Order)
- Many-to-Many (Product ↔ Category)
- Owning vs Inverse side mapping
- BigDecimal for monetary values

Use Case:
- Product management
- Search, filter, and sorting
- Analytics (top selling products)

=====================================================
*/
@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product extends BaseEntity {

    /*
    =====================================================
    PRODUCT FIELDS
    =====================================================
    */
    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false)
    private BigDecimal price;

    private Integer stock;


    /*
    =====================================================
    MANY-TO-MANY (INVERSE SIDE: PRODUCT ↔ ORDER)
    =====================================================

    Description:
    - One product can belong to multiple orders
    - mappedBy refers to "products" field in Order entity

    Behavior:
    - Lazy loaded

    =====================================================
    */
    @ManyToMany(mappedBy = "products")
    private List<Order> orders = new ArrayList<>();


    /*
    =====================================================
    MANY-TO-MANY (OWNING SIDE: PRODUCT ↔ CATEGORY)
    =====================================================

    Description:
    - One product can belong to multiple categories
    - Uses join table: product_categories

    =====================================================
    */
    @ManyToMany
    @JoinTable(
            name = "product_categories",
            joinColumns = @JoinColumn(name = "product_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private List<Category> categories = new ArrayList<>();


    /*
    =====================================================
    HELPER METHODS (BIDIRECTIONAL RELATIONSHIP)
    =====================================================

    Description:
    - Maintains consistency between Product and Category

    =====================================================
    */
    public void addCategory(Category category) {
        categories.add(category);
        category.getProducts().add(this);
    }

    public void removeCategory(Category category) {
        categories.remove(category);
        category.getProducts().remove(this);
    }
}