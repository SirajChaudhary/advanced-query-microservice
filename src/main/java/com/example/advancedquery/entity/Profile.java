package com.example.advancedquery.entity;

import jakarta.persistence.*;
import lombok.*;

/*
=====================================================
ENTITY: PROFILE
=====================================================

Description:
- Represents additional details of a user
- Extends User entity with extra attributes

Concepts:
- One-to-One (Profile ↔ User)
- Owning side with foreign key (user_id)
- Lazy loading

Use Case:
- User profile management
- Fetch strategies and join queries

=====================================================
*/
@Entity
@Table(name = "profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Profile extends BaseEntity {

    /*
    =====================================================
    PROFILE FIELDS
    =====================================================
    */
    private String phoneNumber;

    private String bio;


    /*
    =====================================================
    ONE-TO-ONE RELATIONSHIP (OWNING SIDE)
    =====================================================

    Description:
    - Each profile is associated with exactly one user
    - Foreign key stored in profiles table (user_id)

    Behavior:
    - Lazy loaded
    - unique = true ensures one-to-one mapping

    =====================================================
    */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;
}