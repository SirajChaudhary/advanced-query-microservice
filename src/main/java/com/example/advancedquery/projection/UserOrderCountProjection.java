package com.example.advancedquery.projection;

/*
=====================================================
PROJECTION: USER ORDER COUNT PROJECTION
=====================================================

Description:
- Maps aggregated result of user order count
- Fetches only required fields (name, orderCount)

Concept:
- Interface-based projection for optimized queries
- Avoids loading full User entity

Use Case:
- Dashboard analytics
- User activity tracking

=====================================================
*/
public interface UserOrderCountProjection {

    String getName();

    Long getOrderCount();
}