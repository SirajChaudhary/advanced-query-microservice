package com.example.advancedquery.repository;

import com.example.advancedquery.dto.UserSummaryResponse;
import com.example.advancedquery.entity.OrderStatus;
import com.example.advancedquery.entity.User;
import com.example.advancedquery.entity.UserStatus;
import com.example.advancedquery.projection.UserOrderCountProjection;
import com.example.advancedquery.projection.UserRankingProjection;
import com.example.advancedquery.projection.UserSummaryProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/*
=====================================================
REPOSITORY: USER REPOSITORY
=====================================================

Description:
- Demonstrates multiple query techniques in Spring Data JPA

Concepts Covered:
- Derived Queries
- JPQL Queries
- Native Queries
- Pagination & Sorting
- Aggregation
- Joins & Fetch Join
- Projections
- Subqueries
- EXISTS / NOT EXISTS
- Window Functions

=====================================================
*/
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {

    /*
    =====================================================
    DERIVED QUERY: findByName
    =====================================================

    What is Derived Query?
    - Spring Data JPA automatically generates SQL based on method name

    Method:
    findByName → "name" is a field in User entity

    SQL Equivalent:
    SELECT * FROM users WHERE name = ?

    Behavior:
    - Exact match on name field

    =====================================================
    */
    List<User> findByName(String name);


    /*
    =====================================================
    DERIVED QUERY: findByStatus
    =====================================================

    Method:
    findByStatus → "status" is an enum field in User entity

    SQL:
    SELECT * FROM users WHERE status = ?

    =====================================================
    */
    List<User> findByStatus(UserStatus status);


    /*
    =====================================================
    DERIVED QUERY: findByAgeGreaterThan
    =====================================================

    Method:
    findByAgeGreaterThan → applies ">" condition

    SQL:
    SELECT * FROM users WHERE age > ?

    =====================================================
    */
    List<User> findByAgeGreaterThan(Integer age);


    /*
    =====================================================
    DERIVED QUERY: findByEmail
    =====================================================

    Method:
    findByEmail → unique field lookup

    SQL:
    SELECT * FROM users WHERE email = ?

    Use Case:
    - Login / lookup

    =====================================================
    */
    Optional<User> findByEmail(String email);


    /*
    =====================================================
    PAGINATION + SORTING
    =====================================================

    Description:
    - Fetches users by status with pagination and sorting support

    What is Pagination?
    - Splits large result set into smaller chunks (pages)

    What is Sorting?
    - Orders results based on specified field and direction

    Method:
    findByStatus → filters users by status
    Pageable → controls page number, size, and sorting

    Example:
    GET /api/v1/users/paginated?status=ACTIVE&page=0&size=5&sort=name,asc

    Meaning:
    - page=0 → first page
    - size=5 → 5 records per page
    - sort=name,asc → sort by name ascending

    SQL:
    SELECT * FROM users
    WHERE status = ?
    ORDER BY name ASC
    LIMIT 5 OFFSET 0

    Behavior:
    - Efficient for large datasets
    - Reduces memory usage and response size

    Use Case:
    - User listing APIs
    - Admin dashboards

    =====================================================
    */
    Page<User> findByStatus(UserStatus status, Pageable pageable);


    /*
    =====================================================
    JPQL QUERY: SEARCH (LIKE)
    =====================================================

    Description:
    - Searches users by name using partial match

    What is JPQL?
    - Uses entity and field names instead of table/column names

    SQL Equivalent:
    SELECT * FROM users
    WHERE LOWER(name) LIKE '%keyword%'

    Behavior:
    - Case-insensitive search
    - Partial matching

    =====================================================
    */
    @Query("SELECT u FROM User u WHERE LOWER(u.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<User> searchByName(@Param("keyword") String keyword);


    /*
    =====================================================
    JPQL JOIN QUERY
    =====================================================

    Description:
    - Fetches users who have orders with a specific status

    SQL:
    SELECT u.*
    FROM users u
    JOIN orders o ON u.id = o.user_id
    WHERE o.status = ?

    =====================================================
    */
    @Query("SELECT u FROM User u JOIN u.orders o WHERE o.status = :status")
    List<User> findUsersByOrderStatus(@Param("status") OrderStatus status);


    /*
    =====================================================
    N+1 SOLUTION: FETCH JOIN
    =====================================================

    Description:
    - Fetch user + orders in single query

    SQL:
    SELECT u.*, o.*
    FROM users u
    LEFT JOIN orders o ON u.id = o.user_id

    Behavior:
    - Avoids N+1 problem

    =====================================================
    */
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.orders WHERE u.id = :userId")
    Optional<User> findUserWithOrders(@Param("userId") Long userId);


    /*
    =====================================================
    AGGREGATION (GROUP BY)
    =====================================================

    SQL:
    SELECT status, COUNT(*)
    FROM users
    GROUP BY status

    =====================================================
    */
    @Query("SELECT u.status, COUNT(u) FROM User u GROUP BY u.status")
    List<Object[]> countUsersByStatus();


    /*
    =====================================================
    NATIVE QUERY
    =====================================================

    Description:
    - Uses raw SQL

    SQL:
    SELECT * FROM users WHERE age > ?

    =====================================================
    */
    @Query(value = "SELECT * FROM users u WHERE u.age > :age", nativeQuery = true)
    List<User> findUsersOlderThan(@Param("age") Integer age);


    /*
    =====================================================
    NATIVE QUERY WITH JOIN
    =====================================================

    SQL:
    SELECT DISTINCT u.*
    FROM users u
    JOIN orders o ON u.id = o.user_id
    WHERE o.total_amount > ?

    =====================================================
    */
    @Query(value = """
            SELECT DISTINCT u.*
            FROM users u
            JOIN orders o ON u.id = o.user_id
            WHERE o.total_amount > :amount
            """, nativeQuery = true)
    List<User> findUsersWithOrderAmountGreaterThan(@Param("amount") Double amount);


    /*
    =====================================================
    PROJECTION (INTERFACE)
    =====================================================

    Fetches only required fields

    SQL:
    SELECT id, name, email FROM users

    =====================================================
    */
    @Query("SELECT u.id AS id, u.name AS name, u.email AS email FROM User u")
    List<UserSummaryProjection> findUserSummaries();


    /*
    =====================================================
    DTO PROJECTION (CONSTRUCTOR)
    =====================================================

    Uses "new" keyword in JPQL

    =====================================================
    */
    @Query("SELECT new com.example.advancedquery.dto.UserSummaryResponse(u.id, u.name) FROM User u")
    List<UserSummaryResponse> findUserSummaryDtos();


    /*
    =====================================================
    PROJECTION + JOIN + GROUP BY
    =====================================================

    SQL:
    SELECT u.name, COUNT(o.id)
    FROM users u
    LEFT JOIN orders o ON u.id = o.user_id
    GROUP BY u.name

    =====================================================
    */
    @Query("""
       SELECT u.name AS name, COUNT(o) AS orderCount
       FROM User u LEFT JOIN u.orders o
       GROUP BY u.name
       """)
    List<UserOrderCountProjection> getUserOrderCounts();


    /*
    =====================================================
    N+1 PROBLEM
    =====================================================

    Description:
    - Fetches all users without loading related orders
    - Demonstrates the N+1 query problem

    What happens internally:
    1. First query:
       SELECT * FROM users;

    2. When accessing user.getOrders() for each user:
       SELECT * FROM orders WHERE user_id = 1;
       SELECT * FROM orders WHERE user_id = 2;
       SELECT * FROM orders WHERE user_id = 3;
       ...

    Total Queries:
    - 1 (users) + N (orders per user) = N+1

    Behavior:
    - Triggers multiple additional queries due to LAZY loading

    Problem:
    - High number of DB calls
    - Performance degradation

    =====================================================
    */
    @Query("SELECT u FROM User u")
    List<User> findAllUsers();


    /*
    =====================================================
    N+1 Solution: FETCH JOIN
    =====================================================

    Description:
    - Fetches users along with orders in a single query
    - Solves the N+1 problem

    What happens internally:
    SELECT u.*, o.*
    FROM users u
    LEFT JOIN orders o ON u.id = o.user_id;

    Total Queries:
    - Only 1 query executed

    Behavior:
    - Users and orders loaded together
    - No additional queries when accessing user.getOrders()

    Use Case:
    - Optimized data fetching
    - High-performance APIs

    =====================================================
    */
    @Query("SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.orders")
    List<User> findAllUsersWithOrders();


    /*
    =====================================================
    INDEXED QUERY (EMAIL LOOKUP)
    =====================================================

    Description:
    - Fetches user by email (typically a unique field)

    SQL:
    SELECT * FROM users WHERE email = ?

    Behavior:
    - Fast lookup if email column is indexed
    - Uses direct equality condition

    =====================================================
    */
    @Query("SELECT u FROM User u WHERE u.email = :email")
    User findByEmailFast(@Param("email") String email);


    /*
    =====================================================
    SUBQUERY (ABOVE AVERAGE AGE)
    =====================================================

    Description:
    - Fetches users whose age is greater than average age

    SQL:
    SELECT * FROM users
    WHERE age > (SELECT AVG(age) FROM users)

    Behavior:
    - Uses subquery inside WHERE clause
    - Filters based on aggregated value

    =====================================================
    */
    @Query("""
       SELECT u FROM User u
       WHERE u.age > (SELECT AVG(u2.age) FROM User u2)
       """)
    List<User> findUsersAboveAverageAge();


    /*
    =====================================================
    SUBQUERY (MAX ORDERS)
    =====================================================

    Description:
    - Fetches users having maximum number of orders

    SQL (conceptual):
    SELECT * FROM users
    WHERE order_count = (
        SELECT MAX(order_count) FROM users
    )

    Behavior:
    - Uses SIZE() to count orders per user
    - Compares with maximum order count

    =====================================================
    */
    @Query("""
       SELECT u FROM User u
       WHERE SIZE(u.orders) = (
           SELECT MAX(SIZE(u2.orders)) FROM User u2
       )
       """)
    List<User> findUsersWithMaxOrders();


    /*
    =====================================================
    EXISTS QUERY
    =====================================================

    Description:
    - Fetches users who have at least one order

    SQL:
    SELECT * FROM users u
    WHERE EXISTS (
        SELECT 1 FROM orders o WHERE o.user_id = u.id
    )

    Behavior:
    - Returns users where related records exist
    - Stops checking after first match (efficient)

    =====================================================
    */
    @Query("""
       SELECT u FROM User u
       WHERE EXISTS (
           SELECT o FROM Order o WHERE o.user = u
       )
       """)
    List<User> findUsersWithOrders();


    /*
    =====================================================
    NOT EXISTS QUERY
    =====================================================

    Description:
    - Fetches users who do NOT have any orders

    SQL:
    SELECT * FROM users u
    WHERE NOT EXISTS (
        SELECT 1 FROM orders o WHERE o.user_id = u.id
    )

    Behavior:
    - Returns users with no related records
    - Useful for identifying inactive users

    =====================================================
    */
    @Query("""
       SELECT u FROM User u
       WHERE NOT EXISTS (
           SELECT o FROM Order o WHERE o.user = u
       )
       """)
    List<User> findUsersWithoutOrders();


    /*
    =====================================================
    WINDOW FUNCTION (RANK)
    =====================================================

    Description:
    - Ranks users based on number of orders (highest first)

    What is Window Function?
    - Performs calculations across rows without grouping them into a single result
    - RANK() assigns ranking based on ORDER BY condition

    How it works:
    - COUNT(o.id) → number of orders per user
    - RANK() OVER (...) → assigns rank based on order count

    SQL Behavior:
    SELECT u.name,
           COUNT(o.id),
           RANK() OVER (ORDER BY COUNT(o.id) DESC)
    FROM users u
    LEFT JOIN orders o ON u.id = o.user_id
    GROUP BY u.name;

    Behavior:
    - Users with same order count get same rank
    - Next rank may be skipped (e.g., 1, 1, 3)

    Use Case:
    - Leaderboards
    - Top customers ranking

    =====================================================
    */
    @Query(value = """
    SELECT u.name AS name,
           COUNT(o.id) AS orderCount,
           RANK() OVER (ORDER BY COUNT(o.id) DESC) AS rank
    FROM users u
    LEFT JOIN orders o ON u.id = o.user_id
    GROUP BY u.name
    """, nativeQuery = true)
    List<UserRankingProjection> getUserRanking();


    /*
    =====================================================
    WINDOW FUNCTION (TOP N USERS)
    =====================================================

    Description:
    - Fetches top N users based on order count using ranking

    How it works:
    1. Inner query:
       - Calculates rank using RANK() window function
    2. Outer query:
       - Filters users where rank <= limit

    Example:
    GET /api/v1/users/top-users?limit=3

    SQL Behavior:
    SELECT * FROM (
        SELECT u.name,
               COUNT(o.id),
               RANK() OVER (ORDER BY COUNT(o.id) DESC) AS rank
        FROM users u
        LEFT JOIN orders o ON u.id = o.user_id
        GROUP BY u.name
    ) ranked
    WHERE rank <= :limit;

    Behavior:
    - Returns top N ranked users
    - Includes ties (multiple users can have same rank)

    Use Case:
    - Top customers
    - Business analytics dashboards

    =====================================================
    */
    @Query(value = """
    SELECT * FROM (
        SELECT u.name AS name,
               COUNT(o.id) AS orderCount,
               RANK() OVER (ORDER BY COUNT(o.id) DESC) AS rank
        FROM users u
        LEFT JOIN orders o ON u.id = o.user_id
        GROUP BY u.name
    ) ranked
    WHERE rank <= :limit
    """, nativeQuery = true)
    List<UserRankingProjection> getTopUsers(@Param("limit") int limit);


    /*
    =====================================================
    FETCH INCLUDING SOFT DELETED
    =====================================================

    Description:
    - Fetches all users including those marked as deleted

    SQL:
    SELECT * FROM users

    Behavior:
    - Bypasses soft delete filter
    - Returns both active and deleted records

    Use Case:
    - Admin views
    - Audit and reporting

    =====================================================
    */
    @Query(value = "SELECT * FROM users", nativeQuery = true)
    List<User> findAllIncludingDeleted();
}