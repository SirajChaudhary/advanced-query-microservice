package com.example.advancedquery.projection;

/*
=====================================================
PROJECTION: USER SUMMARY PROJECTION
=====================================================

Description:
- Fetches only basic user details (id, name, email)
- Used for lightweight responses

Concept:
- Interface-based projection
- Avoids loading full User entity

Use Case:
- Listing APIs
- Summary views

=====================================================
*/
public interface UserSummaryProjection {

    Long getId();

    String getName();

    String getEmail();
}