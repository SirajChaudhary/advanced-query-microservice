package com.example.advancedquery.entity;

/*
=====================================================
ENUM: USER STATUS
=====================================================

Description:
- Represents different states of a user

Concept:
- Used with @Enumerated(EnumType.STRING)
- Stored as readable string in database

Use Case:
- Filtering users
- Status-based logic

=====================================================
*/
public enum UserStatus {

    ACTIVE,
    INACTIVE,
    BLOCKED
}