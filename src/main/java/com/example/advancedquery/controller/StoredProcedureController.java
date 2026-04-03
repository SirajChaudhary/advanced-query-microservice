package com.example.advancedquery.controller;

import com.example.advancedquery.service.StoredProcedureService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

/*
=====================================================
CONTROLLER: STORED PROCEDURE CONTROLLER
=====================================================

Description:
- Demonstrates execution of database stored procedures/functions from REST APIs
- Shows how business logic can be pushed to database layer
- Useful for heavy computations and optimized data processing

=====================================================
*/
@RestController
@RequestMapping("/api/v1/sp")
@RequiredArgsConstructor
public class StoredProcedureController {

    private final StoredProcedureService service;

    /*
    =====================================================
    DEMONSTRATE: STORED PROCEDURE CALL (POSTGRES FUNCTION)
    =====================================================

    Description:
    - Calls a PostgreSQL stored function to calculate total revenue for a user
    - Demonstrates executing database-side logic from application layer

    What is Stored Procedure / Function?
    - Predefined SQL logic stored in the database
    - Can perform complex operations like aggregation, joins, loops

    Why use Stored Procedures?
    - Reduces data transfer between application and database
    - Improves performance for heavy operations
    - Centralizes business logic in database

    How we achieve it:
    - Define function in PostgreSQL
    - Call using native query via JPA (EntityManager or repository)

    Example API:
    GET /api/v1/sp/user-revenue?userId=1

    Execution Flow:
    1. API receives userId
    2. Service calls stored function
    3. Database executes aggregation logic
    4. Returns computed result

    SQL Function (example):
    CREATE OR REPLACE FUNCTION get_total_revenue_by_user(user_id BIGINT)
    RETURNS NUMERIC AS $$
    BEGIN
        RETURN (
            SELECT SUM(o.total_amount)
            FROM orders o
            WHERE o.user_id = user_id
        );
    END;
    $$ LANGUAGE plpgsql;

    SQL Call:
    SELECT get_total_revenue_by_user(1);

    Behavior:
    - Executes logic directly in database
    - Returns aggregated value (BigDecimal)
    - Avoids fetching large datasets into application

    Use Case:
    - Financial calculations
    - Reporting and analytics
    - Complex business logic in DB

    =====================================================
    */
    @GetMapping("/user-revenue")
    public BigDecimal getTotalRevenueByUser(@RequestParam Long userId) {
        return service.getTotalRevenueByUser(userId);
    }
}