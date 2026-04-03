package com.example.advancedquery.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

/*
=====================================================
REPOSITORY: STORED PROCEDURE REPOSITORY
=====================================================

Description:
- Executes database-level operations using native queries
- Used for calling stored procedures/functions via EntityManager
- Not tied to a specific entity (no JpaRepository)

=====================================================
*/
@Repository
public class StoredProcedureRepository {

    @PersistenceContext
    private EntityManager entityManager;

    /*
    =====================================================
    DEMONSTRATE: STORED FUNCTION CALL (POSTGRESQL)
    =====================================================

    Description:
    - Calls database function to calculate total revenue for a user

    SQL:
    SELECT get_total_revenue_by_user(:userId)

    Behavior:
    - Executes native query using EntityManager
    - Returns single aggregated value (BigDecimal)
    - Returns 0 if result is null

    Use Case:
    - Financial calculations
    - Aggregation at database level

    =====================================================
    */
    public BigDecimal getTotalRevenueByUser(Long userId) {

        Object result = entityManager
                .createNativeQuery("SELECT get_total_revenue_by_user(:userId)")
                .setParameter("userId", userId)
                .getSingleResult();

        return result != null ? (BigDecimal) result : BigDecimal.ZERO;
    }
}