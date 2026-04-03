package com.example.advancedquery.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/*
=====================================================
ENTITY: CATEGORY
=====================================================

Description:
- Represents product categories
- Used to group products

Concepts:
- Many-to-Many (Category ↔ Product)
- Bidirectional mapping
- Lazy loading

Use Case:
- Product categorization
- Filtering products by category

=====================================================
*/
@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category extends BaseEntity {

    /*
    =====================================================
    CATEGORY FIELDS
    =====================================================
    */
    @Column(nullable = false, unique = true)
    private String name;

    private String description;


    /*
    =====================================================
    MANY-TO-MANY RELATIONSHIP (INVERSE SIDE)
    =====================================================

    Description:
    - One category can have multiple products
    - mappedBy refers to "categories" field in Product entity

    Behavior:
    - Lazy loaded by default

    =====================================================
    */
    @ManyToMany(mappedBy = "categories")
    private List<Product> products = new ArrayList<>();
}