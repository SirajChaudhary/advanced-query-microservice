package com.example.advancedquery.entity;

/*
=====================================================
ENUM: ORDER STATUS
=====================================================

Description:
- Represents different states of an order

Concept:
- Used with @Enumerated(EnumType.STRING) in entity
- Stored as readable string in database

Use Case:
- Order lifecycle management
- Filtering and business logic

=====================================================
*/
public enum OrderStatus {

    CREATED,
    PROCESSING,
    COMPLETED,
    CANCELLED,
    PENDING
}