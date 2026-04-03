package com.example.advancedquery.projection;

/*
=====================================================
PROJECTION: USER RANKING PROJECTION
=====================================================

Description:
- Maps result of ranking query based on order count
- Fetches only required fields (name, orderCount, rank)

Concept:
- Interface-based projection for window function results
- Avoids loading full User entity

Use Case:
- Leaderboards
- Top customers analytics

=====================================================
*/
public interface UserRankingProjection {

    String getName();

    Long getOrderCount();

    Integer getRank();
}