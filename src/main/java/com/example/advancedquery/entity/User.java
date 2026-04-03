package com.example.advancedquery.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.util.ArrayList;
import java.util.List;

/*
=====================================================
ENTITY: USER
=====================================================

Description:
- Core entity representing application users
- Central to relationships with Profile, Orders, and Address

Concepts:
- One-to-One (User ↔ Profile)
- One-to-Many (User ↔ Orders)
- Many-to-One (User → Address)
- Enum mapping
- Soft delete using @SQLDelete

Use Case:
- CRUD operations
- Filtering, searching, and joins
- Aggregations and analytics

=====================================================
*/
@Entity
@SQLDelete(sql = "UPDATE users SET is_deleted = true WHERE id = ?")
@SQLRestriction("is_deleted = false")
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {

    /*
    =====================================================
    BASIC FIELDS
    =====================================================
    */
    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    private Integer age;


    /*
    =====================================================
    ENUM FIELD (STATUS)
    =====================================================
    */
    @Enumerated(EnumType.STRING)
    private UserStatus status;


    /*
    =====================================================
    ONE-TO-ONE (INVERSE SIDE: USER ↔ PROFILE)
    =====================================================

    Description:
    - One user has one profile
    - mappedBy refers to "user" in Profile

    Behavior:
    - Cascade operations applied
    - Lazy loaded

    =====================================================
    */
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Profile profile;


    /*
    =====================================================
    ONE-TO-MANY (USER ↔ ORDERS)
    =====================================================

    Description:
    - One user can have multiple orders

    Behavior:
    - Cascade operations enabled
    - orphanRemoval removes unused child records

    =====================================================
    */
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Order> orders = new ArrayList<>();


    /*
    =====================================================
    MANY-TO-ONE (USER → ADDRESS)
    =====================================================

    Description:
    - Multiple users can share same address
    - Foreign key: address_id

    Behavior:
    - Lazy loaded

    =====================================================
    */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "address_id")
    private Address address;


    /*
    =====================================================
    SOFT DELETE
    =====================================================

    Description:
    - Marks record as deleted instead of physical deletion

    How it works:
    - @SQLDelete → updates is_deleted = true
    - @SQLRestriction → filters out deleted records

    =====================================================
    */
    @Column(name = "is_deleted")
    private boolean isDeleted = false;


    /*
    =====================================================
    HELPER METHODS (BIDIRECTIONAL RELATIONSHIP)
    =====================================================
    */
    public void addOrder(Order order) {
        orders.add(order);
        order.setUser(this);
    }

    public void removeOrder(Order order) {
        orders.remove(order);
        order.setUser(null);
    }
}