package com.example.advancedquery.projection;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/*
=====================================================
PROJECTION: REVENUE TREND PROJECTION
=====================================================

Description:
- Maps result of native query using window function
- Used to represent revenue trend over time

Concept:
- Projection interface maps query result directly
- Avoids loading full entity

Use Case:
- Analytics dashboards
- Revenue trend reporting

=====================================================
*/
public interface RevenueTrendProjection {

    BigDecimal getTotalAmount();

    LocalDateTime getOrderDate();

    BigDecimal getRunningTotal();
}