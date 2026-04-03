package com.example.advancedquery.controller;

import com.example.advancedquery.dto.OrderResponse;
import com.example.advancedquery.dto.UserRequest;
import com.example.advancedquery.dto.UserResponse;
import com.example.advancedquery.dto.UserSummaryResponse;
import com.example.advancedquery.entity.OrderStatus;
import com.example.advancedquery.entity.UserStatus;
import com.example.advancedquery.projection.UserOrderCountProjection;
import com.example.advancedquery.projection.UserRankingProjection;
import com.example.advancedquery.projection.UserSummaryProjection;
import com.example.advancedquery.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/*
=====================================================
CONTROLLER: USER CONTROLLER
=====================================================

Description:
- Exposes REST APIs to demonstrate real-world database queries using Spring Boot + JPA
- Covers basic to advanced query patterns commonly used in microservices
- Each API represents a specific database concept for learning and practical usage

This Controller Demonstrates:
- CRUD operations (Create, Read, Update, Delete)
- Derived queries (method name based)
- Filtering and range queries
- Pagination and sorting
- Search using LIKE queries
- JOIN and FETCH JOIN (N+1 problem + solution)
- Aggregation (COUNT, GROUP BY)
- Native queries (raw SQL)
- Dynamic queries using Specification API
- Projection (Interface + DTO based)
- Subqueries (AVG, MAX)
- EXISTS / NOT EXISTS queries
- Window functions (RANK, Top-N queries)
- Index-based queries (performance optimization)
- One-to-Many relationship handling
- Soft delete data retrieval
=====================================================
*/
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /*
    =====================================================
    DEMONSTRATE: CRUD - CREATE USER (INSERT)
    =====================================================

    Description:
    - Creates a new user record in the database

    Example:
    POST /api/v1/users
    {
      "name": "Rahul Verma",
      "email": "rahul.verma@example.com",
      "age": 27,
      "status": "ACTIVE"
    }

    This internally executes INSERT query.

    SQL:
    INSERT INTO users (...)

    How it works:
      - Accepts JSON request body
      - Converts it into User entity (via DTO now)
      - Saves using JPA

    =====================================================
    */
    @PostMapping
    public UserResponse createUser(@Valid @RequestBody UserRequest user) {
        return userService.createUser(user);
    }


    /*
    =====================================================
    DEMONSTRATE: CRUD - FETCH USER BY ID
    =====================================================

    Description:
    - Retrieves a user using primary key

    Example:
    GET /api/v1/users/1

    SQL:
    SELECT * FROM users WHERE id = 1

    =====================================================
    */
    @GetMapping("/{id}")
    public UserResponse getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }


    /*
    =====================================================
    DEMONSTRATE: CRUD - FETCH ALL USERS
    =====================================================

    Description:
    - Retrieves all users from database

    Example:
    GET /api/v1/users

    SQL:
    SELECT * FROM users

    =====================================================
    */
    @GetMapping
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers();
    }


    /*
    =====================================================
    DEMONSTRATE: CRUD - UPDATE USER
    =====================================================

    Description:
    - Updates an existing user

    Example:
    PUT /api/v1/users/4

    SQL:
    UPDATE users SET ... WHERE id = 4

    =====================================================
    */
    @PutMapping("/{id}")
    public UserResponse updateUser(@PathVariable Long id, @Valid @RequestBody UserRequest updatedUser) {
        return userService.updateUser(id, updatedUser);
    }


    /*
    =====================================================
    DEMONSTRATE: CRUD - DELETE USER
    =====================================================

    Description:
    - Deletes a user by ID

    Example:
    DELETE /api/v1/users/3

    SQL:
    DELETE FROM users WHERE id = 3

    =====================================================
    */
    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }


    /*
    =====================================================
    DEMONSTRATE: DERIVED QUERY (METHOD NAME BASED QUERY)
    =====================================================

    Description:
    - Fetches users by name using Spring Data JPA method naming

    What is Derived Query?
    - A query automatically generated by Spring Data JPA
    - Based on repository method name (no JPQL/SQL written)

    How we achieve it:
    - Define method in repository:
      findByName(String name)

    Spring internally converts it to:
    SELECT * FROM users WHERE name = ?

    Example:
    GET /api/v1/users/by-name?name=Siraj Chaudhary

    Generated SQL:
    SELECT * FROM users WHERE name = 'Siraj Chaudhary'

    Behavior:
    - No manual query writing
    - Convention over configuration

    Use Case:
    - Simple filters (name, email, status)

    =====================================================
    */
    @GetMapping("/by-name")
    public List<UserResponse> getUsersByName(@RequestParam String name) {
        return userService.getUsersByName(name);
    }


    /*
    =====================================================
    DEMONSTRATE: FILTERING QUERY (ENUM BASED FILTER)
    =====================================================

    Description:
    - Filters users based on status (ACTIVE / INACTIVE)

    Example:
    GET /api/v1/users/by-status?status=ACTIVE

    SQL:
    SELECT * FROM users WHERE status = 'ACTIVE'

    Behavior:
    - Uses enum mapping
    - Converts string → enum → query

    Use Case:
    - Active/inactive filtering
    - Admin dashboards

    =====================================================
    */
    @GetMapping("/by-status")
    public List<UserResponse> getUsersByStatus(@RequestParam UserStatus status) {
        return userService.getUsersByStatus(status);
    }


    /*
    =====================================================
    DEMONSTRATE: RANGE QUERY (COMPARISON OPERATOR)
    =====================================================

    Description:
    - Fetches users whose age is greater than given value

    Example:
    GET /api/v1/users/age-greater-than?age=25

    SQL:
    SELECT * FROM users WHERE age > 25

    Behavior:
    - Uses comparison operator (>)
    - Translated via JPQL or derived query

    Use Case:
    - Age-based filtering
    - Eligibility checks

    =====================================================
    */
    @GetMapping("/age-greater-than")
    public List<UserResponse> getUsersByAge(@RequestParam Integer age) {
        return userService.getUsersByAgeGreaterThan(age);
    }


    /*
    =====================================================
    DEMONSTRATE: PAGINATION + SORTING
    =====================================================

    Description:
    This API demonstrates:
    - Pagination → limiting result size
    - Sorting → ordering results

    Example:
    GET /api/v1/users/paginated?status=ACTIVE&page=0&size=5&sort=name,asc

    Meaning:
    - page=0 → first page
    - size=5 → max 5 records
    - sort=name,asc → ascending order

    How we achieve it:
    - Using Pageable & PageRequest
    - Passed to repository layer

    Behavior:
    - DB applies LIMIT + OFFSET
    - Sorting applied using ORDER BY

    SQL Equivalent:
    SELECT * FROM users
    WHERE status='ACTIVE'
    ORDER BY name ASC
    LIMIT 5 OFFSET 0

    Use Case:
    - Large datasets
    - UI tables

    =====================================================
    */
    @GetMapping("/paginated")
    public Page<UserResponse> getUsersPaginated(
            @RequestParam UserStatus status,
            @RequestParam int page,
            @RequestParam int size,
            @RequestParam(defaultValue = "id,asc") String[] sort
    ) {
        return userService.getUsersPaginated(status, page, size, sort);
    }


    /*
    =====================================================
    DEMONSTRATE: SEARCH (LIKE QUERY)
    =====================================================

    Description:
    - Performs partial, case-insensitive search

    Example:
    GET /api/v1/users/search?keyword=siraj

    Matches:
    - Siraj
    - Siraj Chaudhary

    How we achieve it:
    - Using LIKE operator with wildcard (%)
    - Converted to lowercase for case-insensitive match

    SQL:
    SELECT * FROM users WHERE LOWER(name) LIKE '%siraj%'

    Behavior:
    - Uses pattern matching
    - Supports partial search

    Use Case:
    - Search bars
    - Auto-complete

    =====================================================
    */
    @GetMapping("/search")
    public List<UserResponse> searchUsers(@RequestParam String keyword) {
        return userService.searchUsers(keyword);
    }

    /*
    =====================================================
    DEMONSTRATE: JOIN QUERY (USER ↔ ORDERS)
    =====================================================

    Description:
    - Fetches users based on order status
    - Demonstrates JOIN between User and Order entities

    What is JOIN?
    - Combines data from multiple tables using relationships

    How we achieve it:
    - Using JPQL JOIN or repository query
    - Based on entity mapping (User → Orders)

    Example:
    GET /api/v1/users/by-order-status?status=COMPLETED

    SQL Equivalent:
    SELECT u.*
    FROM users u
    JOIN orders o ON u.id = o.user_id
    WHERE o.status = 'COMPLETED'

    Behavior:
    - Filters users using related entity data

    Use Case:
    - Reporting
    - Business analytics

    =====================================================
    */
    @GetMapping("/by-order-status")
    public List<UserResponse> getUsersByOrderStatus(@RequestParam OrderStatus status) {
        return userService.getUsersByOrderStatus(status);
    }


    /*
    =====================================================
    DEMONSTRATE: FETCH JOIN (N+1 PROBLEM SOLUTION)
    =====================================================

    Description:
    - Fetches user along with orders in a single query

    What is N+1 Problem?
    - 1 query to fetch parent
    - N queries to fetch children

    How we solve it:
    - Using FETCH JOIN in JPQL

    Example:
    GET /api/v1/users/1/with-orders

    Without Fetch Join:
    SELECT * FROM users WHERE id = 1
    SELECT * FROM orders WHERE user_id = 1

    With Fetch Join:
    SELECT u.*, o.*
    FROM users u
    LEFT JOIN orders o ON u.id = o.user_id

    Behavior:
    - Eliminates multiple queries
    - Improves performance

    Use Case:
    - Performance optimization

    =====================================================
    */
    @GetMapping("/{id}/with-orders")
    public UserResponse getUserWithOrders(@PathVariable Long id) {
        return userService.getUserWithOrders(id);
    }


    /*
    =====================================================
    DEMONSTRATE: AGGREGATION (GROUP BY)
    =====================================================

    Description:
    - Counts users grouped by status

    What is Aggregation?
    - Operations like COUNT, SUM, AVG

    How we achieve it:
    - Using GROUP BY in JPQL

    Example:
    GET /api/v1/users/count-by-status

    SQL:
    SELECT status, COUNT(*)
    FROM users
    GROUP BY status

    Behavior:
    - Groups data and returns aggregated result

    Use Case:
    - Dashboards
    - Analytics

    =====================================================
    */
    @GetMapping("/count-by-status")
    public List<Object[]> countUsersByStatus() {
        return userService.countUsersByStatus();
    }


    /*
    =====================================================
    DEMONSTRATE: DYNAMIC QUERY (JPA SPECIFICATION)
    =====================================================

    Description:
    - Builds query dynamically based on optional parameters

    What is Specification?
    - JPA Criteria API abstraction
    - Used for dynamic filtering

    How we achieve it:
    - Using Specification interface
    - Combine predicates dynamically

    Example:
    GET /api/v1/users/search-dynamic?name=raj&status=ACTIVE&age=25

    SQL Equivalent:
    SELECT * FROM users
    WHERE name='raj' AND status='ACTIVE' AND age=25

    Behavior:
    - Ignores null parameters
    - Builds query at runtime

    Use Case:
    - Advanced filters
    - Admin panels

    =====================================================
    */
    @GetMapping("/search-dynamic")
    public List<UserResponse> searchUsersDynamic(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) UserStatus status,
            @RequestParam(required = false) Integer age
    ) {
        return userService.searchUsersDynamic(name, status, age);
    }

    /*
    =====================================================
    DEMONSTRATE: PROJECTION (INTERFACE-BASED)
    =====================================================

    Description:
    - Fetches only selected fields (id, name, email) instead of full User entity

    What is Interface-Based Projection?
    - A feature in Spring Data JPA where only required fields are fetched
    - Uses an interface with getter methods
    - Spring maps query result directly to interface

    How we achieve it:
    - Define projection interface (UserSummaryProjection)
    - Repository returns projection instead of entity

    Example:
    GET /api/v1/users/summary

    SQL Equivalent:
    SELECT id, name, email FROM users

    Behavior:
    - Does NOT load full entity
    - Avoids fetching unnecessary relationships
    - Reduces memory usage

    Use Case:
    - Listing APIs
    - Lightweight responses
    - Public APIs

    =====================================================
    */
    @GetMapping("/summary")
    public List<UserSummaryProjection> getUserSummaries() {
        return userService.getUserSummaries();
    }


    /*
    =====================================================
    DEMONSTRATE: PROJECTION WITH AGGREGATION (JOIN + GROUP BY)
    =====================================================

    Description:
    - Fetches user name along with total number of orders per user
    - Combines JOIN + GROUP BY + Projection

    What is Projection with Aggregation?
    - Fetching limited fields along with aggregated values (COUNT, SUM, etc.)
    - Avoids loading full entity and related collections

    How we achieve it:
    - Perform LEFT JOIN between User and Orders
    - Use GROUP BY on user
    - Map result to projection interface (UserOrderCountProjection)

    Example:
    GET /api/v1/users/order-count

    SQL Equivalent:
    SELECT u.name, COUNT(o.id)
    FROM users u
    LEFT JOIN orders o ON u.id = o.user_id
    GROUP BY u.name

    Behavior:
    - Includes users with zero orders (due to LEFT JOIN)
    - Returns aggregated result instead of full entity

    Use Case:
    - Dashboard analytics
    - User activity tracking
    - Reporting APIs

    =====================================================
    */
    @GetMapping("/order-count")
    public List<UserOrderCountProjection> getUserOrderCounts() {
        return userService.getUserOrderCounts();
    }


    /*
    =====================================================
    DEMONSTRATE: DTO PROJECTION
    =====================================================

    Description:
    - Fetches only required fields using DTO

    What is Projection?
    - Selecting partial data instead of full entity

    How we achieve it:
    - Using JPQL constructor expression
    - Mapping directly to DTO

    Example:
    GET /api/v1/users/summary-dto

    SQL:
    SELECT id, name FROM users

    Behavior:
    - Uses "new" keyword in JPQL
    - Reduces data load

    Use Case:
    - Optimized API responses
    - Public APIs

    =====================================================
    */
    @GetMapping("/summary-dto")
    public List<UserSummaryResponse> getUserSummaryDtos() {
        return userService.getUserSummaryDtos();
    }


    /*
    =====================================================
    DEMONSTRATE: ONE-TO-MANY RELATIONSHIP
    =====================================================

    Description:
    - Fetches all orders for a user

    Relationship:
    - One User → Many Orders

    How we achieve it:
    - Using @OneToMany mapping

    Example:
    GET /api/v1/users/1/orders

    SQL:
    SELECT * FROM orders WHERE user_id = 1

    Behavior:
    - Returns related child records

    Use Case:
    - Order history
    - User dashboard

    =====================================================
    */
    @GetMapping("/{id}/orders")
    public List<OrderResponse> getUserOrders(@PathVariable Long id) {
        return userService.getUserOrders(id);
    }


    /*
    =====================================================
    DEMONSTRATE: SOFT DELETE FETCH
    =====================================================

    Description:
    - Fetches all users including soft deleted ones

    What is Soft Delete?
    - Instead of deleting → mark record as deleted

    How we achieve it:
    - Using is_deleted flag

    Example:
    GET /api/v1/users/all

    Behavior:
    - Includes deleted + active users

    Use Case:
    - Admin view
    - Audit tracking

    =====================================================
    */
    @GetMapping("/all")
    public List<UserResponse> getAllIncludingDeleted() {
        return userService.getAllIncludingDeleted();
    }


    /*
    =====================================================
    DEMONSTRATE: EXISTS QUERY
    =====================================================

    Description:
    - Fetches users who have at least one order

    What is EXISTS?
    - Checks if subquery returns any row

    How we achieve it:
    - Using EXISTS clause in query

    Example:
    GET /api/v1/users/with-orders

    SQL:
    SELECT * FROM users u
    WHERE EXISTS (
      SELECT 1 FROM orders o WHERE o.user_id = u.id
    )

    Behavior:
    - Stops evaluation once match found

    Use Case:
    - Active users
    - Engagement tracking

    =====================================================
    */
    @GetMapping("/with-orders")
    public List<UserResponse> getUsersWithOrders() {
        return userService.getUsersWithOrders();
    }


    /*
    =====================================================
    DEMONSTRATE: NOT EXISTS QUERY
    =====================================================

    Description:
    - Fetches users who do NOT have any associated orders
    - Demonstrates filtering using subquery with NOT EXISTS

    What is NOT EXISTS?
    - Returns records where the subquery returns no rows
    - Opposite of EXISTS
    - Efficient for checking absence of related data

    How we achieve it:
    - Using NOT EXISTS clause in JPQL or native query
    - Subquery checks for presence of related orders

    Example:
    GET /api/v1/users/without-orders

    SQL Equivalent:
    SELECT * FROM users u
    WHERE NOT EXISTS (
        SELECT 1 FROM orders o WHERE o.user_id = u.id
    )

    Behavior:
    - Returns only users with zero orders
    - Subquery stops early if any match is found (efficient)

    Use Case:
    - Identify inactive users
    - Cleanup or re-engagement campaigns
    - Business analytics

    =====================================================
    */
    @GetMapping("/without-orders")
    public List<UserResponse> getUsersWithoutOrders() {
        return userService.getUsersWithoutOrders();
    }


    /*
    =====================================================
    DEMONSTRATE: SUBQUERY
    =====================================================

    Description:
    - Fetch users whose age is greater than average

    What is Subquery?
    - Query inside another query

    How we achieve it:
    - Nested SELECT statement

    Example:
    GET /api/v1/users/above-average-age

    SQL:
    SELECT * FROM users
    WHERE age > (SELECT AVG(age) FROM users)

    Behavior:
    - Inner query executes first

    Use Case:
    - Analytics
    - Benchmark comparison

    =====================================================
    */
    @GetMapping("/above-average-age")
    public List<UserResponse> getUsersAboveAverageAge() {
        return userService.getUsersAboveAverageAge();
    }


    /*
    =====================================================
    DEMONSTRATE: WINDOW FUNCTION (RANK)
    =====================================================

    Description:
    - Ranks users based on number of orders

    What is Window Function?
    - Performs calculation across rows without grouping

    How we achieve it:
    - Using SQL window functions (RANK)

    Example:
    GET /api/v1/users/ranking

    SQL:
    SELECT user_id,
           RANK() OVER (ORDER BY COUNT(order_id) DESC)
    FROM orders

    Behavior:
    - Assigns ranking without collapsing rows

    Use Case:
    - Leaderboards
    - Top users

    =====================================================
    */
    @GetMapping("/ranking")
    public List<UserRankingProjection> getUserRanking() {
        return userService.getUserRanking();
    }

    /*
    =====================================================
    DEMONSTRATE: NATIVE QUERY
    =====================================================

    Description:
    - Fetch users older than a given age using raw SQL

    What is Native Query?
    - Direct SQL query instead of JPQL
    - Useful for DB-specific features or complex queries

    How we achieve it:
    - Using @Query(nativeQuery = true)

    Example:
    GET /api/v1/users/native/age?age=30

    SQL:
    SELECT * FROM users WHERE age > 30

    Behavior:
    - Bypasses JPQL
    - Uses database-specific execution

    Use Case:
    - Complex queries
    - Performance optimization

    =====================================================
    */
    @GetMapping("/native/age")
    public List<UserResponse> getUsersOlderThan(@RequestParam Integer age) {
        return userService.getUsersOlderThan(age);
    }


    /*
    =====================================================
    DEMONSTRATE: NATIVE QUERY WITH JOIN
    =====================================================

    Description:
    - Fetch users whose total order amount exceeds given value

    How we achieve it:
    - Native SQL with JOIN between users and orders

    Example:
    GET /api/v1/users/native/high-spenders?amount=1000

    SQL:
    SELECT u.*
    FROM users u
    JOIN orders o ON u.id = o.user_id
    WHERE o.total_amount > 1000

    Behavior:
    - Combines JOIN + native SQL
    - Useful for complex reporting

    Use Case:
    - Revenue analytics
    - High-value customers

    =====================================================
    */
    @GetMapping("/native/high-spenders")
    public List<UserResponse> getHighSpendingUsers(@RequestParam Double amount) {
        return userService.getHighSpendingUsers(amount);
    }


    /*
    =====================================================
    DEMONSTRATE: INDEXED QUERY (SEARCH BY EMAIL)
    =====================================================

    Description:
    - Fetch user using email field

    What is Indexing?
    - Database optimization technique
    - Improves lookup speed

    How we achieve it:
    - Add index on email column

    Example:
    GET /api/v1/users/by-email?email=raj@gmail.com

    SQL:
    SELECT * FROM users WHERE email = 'raj@gmail.com'

    Behavior:
    - Fast lookup if indexed
    - Slow if not indexed (full table scan)

    Use Case:
    - Login systems
    - User lookup

    =====================================================
    */
    @GetMapping("/by-email")
    public UserResponse getUserByEmail(@RequestParam String email) {
        return userService.getUserByEmail(email);
    }


    /*
    =====================================================
    DEMONSTRATE: SUBQUERY WITH MAX AGGREGATION
    =====================================================

    Description:
    - Fetch users who have maximum number of orders

    How we achieve it:
    - Subquery to calculate max order count
    - Outer query filters matching users

    Example:
    GET /api/v1/users/max-orders

    SQL:
    SELECT *
    FROM users
    WHERE order_count = (
        SELECT MAX(order_count) FROM (...)
    )

    Behavior:
    - Finds top users based on activity

    Use Case:
    - Top customers
    - Leaderboards

    =====================================================
    */
    @GetMapping("/max-orders")
    public List<UserResponse> getUsersWithMaxOrders() {
        return userService.getUsersWithMaxOrders();
    }


    /*
    =====================================================
    DEMONSTRATE: N+1 PROBLEM
    =====================================================

    Description:
    - Demonstrates inefficient query execution due to lazy loading
    - Occurs when fetching parent and child entities separately

    What is N+1 Problem?
    - 1 query fetches parent data (users)
    - N additional queries fetch child data (orders per user)

    How it happens:
    - Due to lazy loading of relationships (User → Orders)

    Example:
    GET /api/v1/users/n-plus-one

    Execution:
    1 query → fetch users
    N queries → fetch orders for each user

    Total Queries:
    1 + N

    Problem:
    - Performance degradation
    - High database load

    How to observe:
    - Enable Hibernate SQL logs
    - Notice multiple queries executed

    Use Case:
    - Demonstration purpose only (should be avoided in production)

    =====================================================
    */
    @GetMapping("/n-plus-one")
    public List<UserResponse> getUsersWithNPlusOneProblem() {
        return userService.getAllUsersWithNPlusOne();
    }


    /*
    =====================================================
    DEMONSTRATE: FETCH JOIN OPTIMIZATION (N+1 FIX)
    =====================================================

    Description:
    - Solves N+1 problem using FETCH JOIN
    - Fetches parent and child data in a single query

    What is FETCH JOIN?
    - A JPQL feature to load related entities together
    - Avoids lazy loading multiple queries

    How we achieve it:
    - Using LEFT JOIN FETCH in JPQL

    Example:
    GET /api/v1/users/optimized

    SQL Equivalent:
    SELECT u.*, o.*
    FROM users u
    LEFT JOIN orders o ON u.id = o.user_id

    Behavior:
    - Single query execution
    - Eliminates N+1 problem
    - Improves performance

    Use Case:
    - High-performance APIs
    - Data-heavy endpoints

    =====================================================
    */
    @GetMapping("/optimized")
    public List<UserResponse> getUsersOptimized() {
        return userService.getAllUsersOptimized();
    }


    /*
    =====================================================
    DEMONSTRATE: WINDOW FUNCTION WITH LIMIT (TOP-N)
    =====================================================

    Description:
    - Fetch top N users based on ranking (order count)

    What is Top-N Query?
    - Fetch limited top records based on ranking

    How we achieve it:
    - Using window function + filtering

    Example:
    GET /api/v1/users/top-users?limit=3

    Behavior:
    - Calculates rank
    - Returns top N users

    SQL:
    SELECT *
    FROM (
        SELECT u.*, RANK() OVER (ORDER BY COUNT(o.id) DESC)
    ) ranked
    WHERE rank <= 3

    Use Case:
    - Leaderboards
    - Business insights

    =====================================================
    */
    @GetMapping("/top-users")
    public List<UserRankingProjection> getTopUsers(@RequestParam int limit) {
        return userService.getTopUsers(limit);
    }
}