package com.example.advancedquery.controller;

import com.example.advancedquery.dto.OrderRequest;
import com.example.advancedquery.dto.OrderResponse;
import com.example.advancedquery.dto.UserResponse;
import com.example.advancedquery.entity.OrderStatus;
import com.example.advancedquery.projection.RevenueTrendProjection;
import com.example.advancedquery.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/*
=====================================================
CONTROLLER: ORDER CONTROLLER
=====================================================

Description:
- Exposes REST APIs to demonstrate advanced database queries on Orders
- Covers transactions, joins, aggregation, native queries, window functions, and locking
- Each API represents real-world microservice scenarios

=====================================================
*/
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /*
    =====================================================
    DEMONSTRATE: CRUD - CREATE ORDER (TRANSACTION)
    =====================================================

    Description:
    - Creates a new order in the database

    Example:
    POST /api/v1/orders

    SQL:
    INSERT INTO orders (...)

    Behavior:
    - Validates request using @Valid
    - Executes within transaction

    Use Case:
    - Order placement

    =====================================================
    */
    @PostMapping
    public OrderResponse createOrder(@Valid @RequestBody OrderRequest order) {
        return orderService.createOrder(order);
    }


    /*
    =====================================================
    DEMONSTRATE: BULK INSERT (TRANSACTION)
    =====================================================

    Description:
    - Inserts multiple orders in a single transaction

    How it works:
    - All inserts are wrapped in one transaction

    Example API:
    POST /api/v1/orders/bulk

    Behavior:
    - If one insert fails → rollback entire transaction

    Use Case:
    - Batch processing
    - Data migration

    =====================================================
    */
    @PostMapping("/bulk")
    public List<OrderResponse> createBulkOrders(@Valid @RequestBody List<OrderRequest> orders) {
        return orderService.createBulkOrders(orders);
    }


    /*
    =====================================================
    DEMONSTRATE: FILTERING QUERY (ENUM BASED)
    =====================================================

    Description:
    - Fetches orders by status

    How it works:
    - Converts request parameter to enum

    Example API:
    GET /api/v1/orders/by-status?status=COMPLETED

    SQL Behavior:
    SELECT * FROM orders WHERE status = 'COMPLETED'

    Use Case:
    - Order tracking
    - Admin dashboards

    =====================================================
    */
    @GetMapping("/by-status")
    public List<OrderResponse> getOrdersByStatus(@RequestParam OrderStatus status) {
        return orderService.getOrdersByStatus(status);
    }


    /*
    =====================================================
    DEMONSTRATE: DATE RANGE QUERY
    =====================================================

    Description:
    - Fetches orders between two dates

    How it works:
    - Uses BETWEEN condition

    Example API:
    GET /api/v1/orders/by-date?start=2025-01-01T00:00:00&end=2025-12-31T23:59:59

    SQL Behavior:
    SELECT * FROM orders
    WHERE order_date BETWEEN start AND end

    Use Case:
    - Reports
    - Time-based filtering

    =====================================================
    */
    @GetMapping("/by-date")
    public List<OrderResponse> getOrdersByDateRange(
            @RequestParam LocalDateTime start,
            @RequestParam LocalDateTime end
    ) {
        return orderService.getOrdersByDateRange(start, end);
    }


    /*
    =====================================================
    DEMONSTRATE: FETCH JOIN (ORDER ↔ USER)
    =====================================================

    Description:
    - Fetches orders along with user details

    What is FETCH JOIN?
    - Loads related entities in a single query
    - Avoids N+1 problem

    How it works:
    - Joins orders and users tables

    Example API:
    GET /api/v1/orders/with-user?status=COMPLETED

    SQL Behavior:
    SELECT o.*, u.*
    FROM orders o
    JOIN users u ON o.user_id = u.id

    Use Case:
    - Order details view
    - Performance optimization

    =====================================================
    */
    @GetMapping("/with-user")
    public List<OrderResponse> getOrdersWithUser(@RequestParam OrderStatus status) {
        return orderService.getOrdersWithUser(status);
    }


    /*
    =====================================================
    DEMONSTRATE: AGGREGATION (SUM)
    =====================================================

    Description:
    - Calculates total revenue from all orders

    What is Aggregation?
    - Computes summary values like SUM, COUNT

    How it works:
    - Adds all order amounts

    Example API:
    GET /api/v1/orders/total-revenue

    SQL Behavior:
    SELECT SUM(total_amount) FROM orders

    Use Case:
    - Financial dashboards
    - Business metrics

    =====================================================
    */
    @GetMapping("/total-revenue")
    public Double getTotalRevenue() {
        return orderService.getTotalRevenue();
    }


    /*
    =====================================================
    DEMONSTRATE: GROUP BY (AGGREGATION)
    =====================================================

    Description:
    - Counts number of orders grouped by status

    What is GROUP BY?
    - Groups rows with same values
    - Applies aggregation like COUNT, SUM

    How it works:
    - Orders are grouped by status
    - Count is calculated for each group

    Example API:
    GET /api/v1/orders/count-by-status

    SQL Behavior:
    SELECT status, COUNT(*)
    FROM orders
    GROUP BY status

    Use Case:
    - Order distribution analytics
    - Dashboard metrics

    =====================================================
    */
    @GetMapping("/count-by-status")
    public List<Object[]> countOrdersByStatus() {
        return orderService.countOrdersByStatus();
    }


    /*
    =====================================================
    DEMONSTRATE: NATIVE QUERY
    =====================================================

    Description:
    - Fetches high-value orders based on amount

    What is Native Query?
    - Direct SQL execution for complex or optimized queries

    How it works:
    - Filters orders using amount condition

    How we achieve it:
    - Using native SQL query

    Example API:
    GET /api/v1/orders/high-value?amount=1000

    SQL Behavior:
    SELECT * FROM orders WHERE total_amount > 1000

    Behavior:
    - Executes raw SQL
    - Bypasses JPQL limitations

    Use Case:
    - Performance optimization
    - Complex filtering

    =====================================================
    */
    @GetMapping("/high-value")
    public List<OrderResponse> getHighValueOrders(@RequestParam Double amount) {
        return orderService.getHighValueOrders(amount);
    }


    /*
    =====================================================
    DEMONSTRATE: NATIVE QUERY WITH JOIN
    =====================================================

    Description:
    - Fetches orders based on user name using native SQL

    What is Native Query?
    - Direct SQL execution bypassing JPQL
    - Allows database-specific operations

    How it works:
    - Joins orders and users tables
    - Filters based on user name

    How we achieve it:
    - Using @Query(nativeQuery = true)

    Example API:
    GET /api/v1/orders/by-user-name?name=Raj

    Execution Flow:
    1. Join users and orders tables
    2. Apply filter on user name
    3. Return matching orders

    SQL Behavior:
    SELECT o.*
    FROM orders o
    JOIN users u ON o.user_id = u.id
    WHERE u.name = 'Raj'

    Use Case:
    - Reporting
    - User-based filtering

    =====================================================
    */
    @GetMapping("/by-user-name")
    public List<OrderResponse> getOrdersByUserName(@RequestParam String name) {
        return orderService.getOrdersByUserName(name);
    }


    /*
    =====================================================
    DEMONSTRATE: WINDOW FUNCTION (RUNNING TOTAL)
    =====================================================

    Description:
    - Calculates cumulative revenue over time

    What is Window Function?
    - Performs calculations across rows without grouping them
    - Keeps individual row data intact

    How it works:
    - Applies function over a "window" of rows
    - Does not collapse rows like GROUP BY

    How we achieve it:
    - Using SQL window function SUM() OVER()

    Example API:
    GET /api/v1/orders/revenue-trend

    Execution Flow:
    1. Orders are sorted by order_date
    2. Running total is calculated for each row
    3. Each row contains cumulative sum

    Behavior:
    - Maintains row-level details
    - Adds computed running total column

    SQL Behavior:
    SELECT order_date,
           total_amount,
           SUM(total_amount) OVER (ORDER BY order_date)
    FROM orders

    Use Case:
    - Financial dashboards
    - Growth trend analysis

    =====================================================
    */
    @GetMapping("/revenue-trend")
    public List<RevenueTrendProjection> getRevenueTrend() {
        return orderService.getRevenueTrend();
    }


    /*
    =====================================================
    DEMONSTRATE: MANY-TO-ONE RELATIONSHIP (ORDER → USER)
    =====================================================

    Description:
    - Fetches user details associated with a given order

    Example:
    GET /api/v1/orders/1/user

    Execution Flow:
    1. Fetch order by ID
    2. Access associated user from order
    3. Return user details

    SQL:
    SELECT u.*
    FROM users u
    JOIN orders o ON u.id = o.user_id
    WHERE o.id = 1

    Behavior:
    - Uses relationship mapping

    Use Case:
    - Order detail view
    - Fetch customer information for an order

    =====================================================
    */
    @GetMapping("/{id}/user")
    public UserResponse getUserByOrder(@PathVariable Long id) {
        return orderService.getUserByOrder(id);
    }


    /*
    =====================================================
    DEMONSTRATE: PESSIMISTIC LOCKING
    =====================================================

    Description:
    - Updates an order by locking the database row
    - Prevents other transactions from reading/updating the same record

    What is Pessimistic Locking?
    - A concurrency control mechanism
    - Locks the row immediately when accessed
    - Other transactions must wait until lock is released

    How it works:
    - Database applies a lock on the selected row
    - No other transaction can modify it until current transaction completes

    How we achieve it:
    - Using SELECT ... FOR UPDATE (via JPA LockModeType.PESSIMISTIC_WRITE)

    Example API:
    POST /api/v1/orders/1/lock?status=COMPLETED

    Execution Flow:
    1. Transaction fetches order with lock
    2. Row is locked in DB
    3. Other transactions trying to update will wait
    4. Current transaction updates and releases lock

    Behavior:
    - Row-level locking
    - Prevents concurrent modifications
    - May block other transactions

    SQL Behavior (conceptual):
    SELECT * FROM orders WHERE id = 1 FOR UPDATE

    Advantages:
    - Strong consistency
    - Prevents conflicts completely

    Limitations:
    - Can cause blocking
    - May reduce performance under high load

    Use Case:
    - Payment processing
    - Critical updates requiring strict consistency

    =====================================================
    */
    @PostMapping("/{id}/lock")
    public void lockOrder(
            @PathVariable Long id,
            @RequestParam OrderStatus status
    ) {
        orderService.updateOrderWithLock(id, status);
    }


    /*
    =====================================================
    DEMONSTRATE: OPTIMISTIC LOCKING
    =====================================================

    Description:
    - Updates an order safely in concurrent environments
    - Prevents lost updates when multiple users try to modify the same record

    What is Optimistic Locking?
    - A concurrency control mechanism
    - Does NOT lock the row during read
    - Instead, it checks if data was modified before updating

    How it works:
    - A "version" field is added to the entity
    - Every update increments the version
    - While updating:
        → If version matches → update succeeds
        → If version changed → update fails (conflict detected)

    How we achieve it:
    - Add @Version field in Order entity

    Example:
    @Entity
    public class Order {
        @Version
        private Long version;
    }

    Example API:
    POST /api/v1/orders/1/optimistic-lock?status=CANCELLED

    Execution Flow:
    1. Read order (version = 1)
    2. Another user updates it → version becomes 2
    3. Current update tries with version = 1
    4. Exception thrown (OptimisticLockException)

    Behavior:
    - No database locking during read
    - Detects conflict at update time
    - Throws exception if version mismatch

    SQL Behavior (conceptual):
    UPDATE orders
    SET status = 'CANCELLED', version = version + 1
    WHERE id = 1 AND version = 1

    → If 0 rows updated → conflict detected

    Advantages:
    - No locks → better performance
    - Works well in high-read systems
    - Scales easily

    Limitations:
    - Not suitable for high-conflict scenarios

    Use Case:
    - E-commerce order updates
    - Inventory systems
    - Distributed systems

    =====================================================
    */
    @PostMapping("/{id}/optimistic-lock")
    public void optimisticLockOrder(
            @PathVariable Long id,
            @RequestParam OrderStatus status
    ) {
        orderService.updateOrderOptimistic(id, status);
    }
}