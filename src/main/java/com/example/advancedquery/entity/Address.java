package com.example.advancedquery.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/*
=====================================================
ENTITY: ADDRESS
=====================================================

Description:
- Represents address details shared by multiple users
- Acts as parent in one-to-many relationship with User

Concepts:
- One-to-Many (Address → Users)
- Bidirectional mapping
- Lazy loading for performance

Use Case:
- User address management
- Location-based filtering

=====================================================
*/
@Entity
@Table(name = "addresses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Address extends BaseEntity {

    /*
    =====================================================
    ADDRESS FIELDS
    =====================================================
    */
    private String street;

    private String city;

    private String state;

    private String country;

    private String zipCode;


    /*
    =====================================================
    ONE-TO-MANY RELATIONSHIP (INVERSE SIDE)
    =====================================================

    Description:
    - One address can be associated with multiple users
    - mappedBy refers to "address" field in User entity

    Behavior:
    - Lazy loaded (users fetched only when accessed)

    =====================================================
    */
    @OneToMany(mappedBy = "address", fetch = FetchType.LAZY)
    private List<User> users = new ArrayList<>();
}