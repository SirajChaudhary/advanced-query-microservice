package com.example.advancedquery.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/*
=====================================================
ENTITY: ORDER
=====================================================

Description:
- Represents a user's order in the system
- Central entity connecting User and Product

Concepts:
- Many-to-One (Order → User)
- Many-to-Many (Order ↔ Product)
- Join table mapping
- Optimistic locking (@Version)
- BigDecimal for monetary values

Use Case:
- Order management
- Revenue calculations
- Join and aggregation queries

=====================================================
*/
@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order extends BaseEntity {

    /*
    =====================================================
    ORDER FIELDS
    =====================================================
    */
    @Column(nullable = false)
    private String orderNumber;

    @Column(nullable = false)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private LocalDateTime orderDate;


    /*
    =====================================================
    OPTIMISTIC LOCKING (@Version)
    =====================================================

    Description:
    - Used to handle concurrent updates safely

    Behavior:
    - Incremented on each update
    - Detects conflicts when multiple updates happen

    =====================================================
    */
    @Version
    private Long version;


    /*
    =====================================================
    MANY-TO-ONE RELATIONSHIP (ORDER → USER)
    =====================================================

    Description:
    - Many orders belong to one user
    - Foreign key: user_id

    Behavior:
    - Lazy loaded

    =====================================================
    */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;


    /*
    =====================================================
    MANY-TO-MANY RELATIONSHIP (ORDER ↔ PRODUCT)
    =====================================================

    Description:
    - One order can contain multiple products
    - Uses join table: order_products

    =====================================================
    */
    @ManyToMany
    @JoinTable(
            name = "order_products",
            joinColumns = @JoinColumn(name = "order_id"),
            inverseJoinColumns = @JoinColumn(name = "product_id")
    )
    private List<Product> products = new ArrayList<>();


    /*
    =====================================================
    HELPER METHODS (BIDIRECTIONAL RELATIONSHIP)
    =====================================================

    Description:
    - Maintains consistency between Order and Product

    =====================================================
    */
    public void addProduct(Product product) {
        products.add(product);
        product.getOrders().add(this);
    }

    public void removeProduct(Product product) {
        products.remove(product);
        product.getOrders().remove(this);
    }
}