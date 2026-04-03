package com.example.advancedquery.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/*
=====================================================
BASE ENTITY (COMMON AUDIT FIELDS)
=====================================================

Description:
- Provides common fields for all entities
- Enables auditing (created/updated info)
- Promotes code reuse

Concepts:
- @MappedSuperclass for inheritance
- Lifecycle callbacks (@PrePersist, @PreUpdate)

Use Case:
- Tracking record history
- Debugging and auditing

=====================================================
*/
@MappedSuperclass
@Getter
@Setter
public abstract class BaseEntity {

    /*
    =====================================================
    PRIMARY KEY
    =====================================================
    */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    /*
    =====================================================
    AUDIT FIELDS
    =====================================================
    */
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "created_by", updatable = false)
    private String createdBy;

    @Column(name = "updated_by")
    private String updatedBy;


    /*
    =====================================================
    LIFECYCLE CALLBACK: CREATE
    =====================================================

    Behavior:
    - Sets createdAt and updatedAt timestamps
    - Assigns default createdBy/updatedBy

    =====================================================
    */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();

        // Replace with logged-in user later
        this.createdBy = "SYSTEM";
        this.updatedBy = "SYSTEM";
    }


    /*
    =====================================================
    LIFECYCLE CALLBACK: UPDATE
    =====================================================

    Behavior:
    - Updates updatedAt timestamp
    - Updates updatedBy field

    =====================================================
    */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();

        // Replace with logged-in user later
        this.updatedBy = "SYSTEM";
    }
}