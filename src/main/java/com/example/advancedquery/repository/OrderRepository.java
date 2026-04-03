package com.example.advancedquery.repository;

import com.example.advancedquery.entity.Order;
import com.example.advancedquery.entity.OrderStatus;
import com.example.advancedquery.projection.RevenueTrendProjection;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/*
=====================================================
REPOSITORY: ORDER REPOSITORY
=====================================================

Concepts Covered:
- Derived Queries
- Joins
- Aggregations
- Native Queries
- Locking
    - Optimistic
    - Pessimistic

=====================================================
*/
public interface OrderRepository extends JpaRepository<Order, Long> {

    /*
    =====================================================
    DERIVED QUERY: findByStatus
    =====================================================

    Description:
    - Fetches orders based on status

    SQL:
    SELECT * FROM orders WHERE status = ?

    =====================================================
    */
    List<Order> findByStatus(OrderStatus status);


    /*
    =====================================================
    DERIVED QUERY: DATE RANGE
    =====================================================

    Description:
    - Fetches orders between given date range

    SQL:
    SELECT * FROM orders
    WHERE order_date BETWEEN ? AND ?

    =====================================================
    */
    List<Order> findByOrderDateBetween(LocalDateTime start, LocalDateTime end);


    /*
    =====================================================
    JPQL FETCH JOIN (ORDER ↔ USER)
    =====================================================

    Description:
    - Fetches orders along with user details in single query

    SQL:
    SELECT o.*, u.*
    FROM orders o
    JOIN users u ON o.user_id = u.id
    WHERE o.status = ?

    Behavior:
    - Avoids N+1 problem

    =====================================================
    */
    @Query("SELECT o FROM Order o JOIN FETCH o.user WHERE o.status = :status")
    List<Order> findOrdersWithUser(@Param("status") OrderStatus status);


    /*
    =====================================================
    AGGREGATION (SUM)
    =====================================================

    Description:
    - Calculates total revenue from all orders

    SQL:
    SELECT SUM(total_amount) FROM orders

    =====================================================
    */
    @Query("SELECT SUM(o.totalAmount) FROM Order o")
    Double getTotalRevenue();


    /*
    =====================================================
    AGGREGATION (GROUP BY)
    =====================================================

    Description:
    - Counts orders grouped by status

    SQL:
    SELECT status, COUNT(*)
    FROM orders
    GROUP BY status

    =====================================================
    */
    @Query("SELECT o.status, COUNT(o) FROM Order o GROUP BY o.status")
    List<Object[]> countOrdersByStatus();


    /*
    =====================================================
    NATIVE QUERY: HIGH VALUE ORDERS
    =====================================================

    Description:
    - Fetches orders with amount greater than given value

    SQL:
    SELECT * FROM orders WHERE total_amount > ?

    =====================================================
    */
    @Query(value = "SELECT * FROM orders WHERE total_amount > :amount", nativeQuery = true)
    List<Order> findHighValueOrders(@Param("amount") Double amount);


    /*
    =====================================================
    NATIVE QUERY WITH JOIN
    =====================================================

    Description:
    - Fetches orders based on user name

    SQL:
    SELECT o.*
    FROM orders o
    JOIN users u ON o.user_id = u.id
    WHERE u.name = ?

    =====================================================
    */
    @Query(value = """
            SELECT o.*
            FROM orders o
            JOIN users u ON o.user_id = u.id
            WHERE u.name = :name
            """, nativeQuery = true)
    List<Order> findOrdersByUserName(@Param("name") String name);


    /*
    =====================================================
    WINDOW FUNCTION (RUNNING TOTAL)
    =====================================================

    Description:
    - Calculates cumulative revenue over time

    What is Window Function?
    - Performs calculations across rows without grouping them

    SQL:
    SELECT order_date,
           total_amount,
           SUM(total_amount) OVER (ORDER BY order_date)
    FROM orders

    Behavior:
    - Adds running total column for each row

    =====================================================
    */
    @Query(value = """
        SELECT o.order_date AS orderDate,
               o.total_amount AS totalAmount,
               SUM(o.total_amount) OVER (ORDER BY o.order_date) AS runningTotal
        FROM orders o
        """, nativeQuery = true)
    List<RevenueTrendProjection> getRevenueTrend();


    /*
    =====================================================
    PESSIMISTIC LOCK (ROW LEVEL LOCK)
    =====================================================

    Description:
    - Locks the selected row to prevent concurrent updates

    How it works:
    - Applies database-level lock (SELECT ... FOR UPDATE)

    SQL:
    SELECT * FROM orders WHERE id = ? FOR UPDATE

    Behavior:
    - Other transactions must wait until lock is released

    Use Case:
    - Payment processing
    - Critical updates

    =====================================================
    */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM Order o WHERE o.id = :id")
    Optional<Order> findByIdForUpdate(@Param("id") Long id);
}