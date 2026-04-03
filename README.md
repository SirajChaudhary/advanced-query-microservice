# Advanced Query Microservice

In real-world applications, the efficiency of your system often depends on how well you write database queries.

While basic CRUD operations are straightforward, production systems demand much more:
- Filtering large volumes of data efficiently
- Joining multiple tables to fetch meaningful insights
- Performing aggregations for analytics and reporting
- Optimizing queries to reduce database load
- Building dynamic queries based on user-driven inputs

Poorly designed queries can quickly become a bottleneck:
- APIs become slow and unresponsive
- Database load increases significantly
- System scalability is affected
- Issues like the N+1 problem degrade performance

Mastering query design is not just an optimization. It's essential for building scalable and high-performance applications.

---

# Overview

This microservice is built to demonstrate:

- How to write **basic to advanced database queries**
- How to expose them via **REST APIs**
- How to handle **performance issues like N+1 problem**
- How to implement **real-world querying patterns**

It serves as a **complete reference for JPA query techniques** used in production systems.


---

# What This Microservice Demonstrates

This service covers a wide range of query techniques used in real-world applications:

- CRUD operations using JPA
- Derived queries (method name-based queries)
- Pagination and sorting for large datasets
- Search using LIKE queries
- JOIN and FETCH JOIN for relational data
- N+1 problem and its optimization
- Aggregations (COUNT, SUM, GROUP BY)
- Native SQL queries
- Dynamic queries using Specification API
- Projections (interface and DTO based)
- Subqueries (AVG, MAX)
- EXISTS / NOT EXISTS queries
- Window functions (RANK, Top-N queries)
- Indexed queries for performance optimization
- Relationship handling (One-to-Many, Many-to-Many)
- Soft delete handling
- Stored procedure execution

---

# Technology Stack

- Java 21
- Spring Boot (REST APIs)
- Spring Data JPA (Hibernate)
- PostgreSQL
- Lombok
- Maven

---

# Architecture

Client → Controller → Service → Repository → Database

- Controller: Handles API requests
- Service: Business logic
- Repository: Database interaction (JPA)
- Database: PostgreSQL

---

# APIs and Concepts

## User APIs

### CRUD OPERATIONS
- POST `/api/v1/users` → Create user
- GET `/api/v1/users/1` → Get user by ID
- GET `/api/v1/users` → Get all users
- PUT `/api/v1/users/1` → Update user
- DELETE `/api/v1/users/1` → Delete user

What it does:
Handles creation, retrieval, update, and deletion of users.

### DERIVED QUERY (METHOD NAME BASED)
- GET `/api/v1/users/by-name?name=Siraj Chaudhary` → Find users by name
- GET `/api/v1/users/by-status?status=ACTIVE` → Filter users by status
- GET `/api/v1/users/age-greater-than?age=25` → Filter users by age

What it does:
Automatically generates queries from method names without writing SQL.

### PAGINATION AND SORTING
- GET `/api/v1/users/paginated?status=ACTIVE&page=0&size=5&sort=name,asc` → Get paginated user list

What it does:
Fetches users in pages and sorts results for efficient data handling.

### SEARCH (LIKE QUERY)
- GET `/api/v1/users/search?keyword=siraj` → Search users by keyword

What it does:
Performs partial and case-insensitive search.

### JOIN QUERY
- GET `/api/v1/users/by-order-status?status=COMPLETED` → Find users by order status

What it does:
Fetches users based on related order data using join.

### N+1 PROBLEM
- GET `/api/v1/users/n-plus-one` → Demonstrate N+1 issue

What it does:
Shows inefficient query execution with multiple database calls.

### FETCH JOIN (N+1 FIX)
- GET `/api/v1/users/optimized` → Fetch users with orders efficiently

What it does:
Fetches users and orders in a single query to improve performance.

### AGGREGATION (COUNT, GROUP BY)
- GET `/api/v1/users/count-by-status` → Count users by status

What it does:
Aggregates user data using group by.

### NATIVE QUERY
- GET `/api/v1/users/native/age?age=30` → Fetch users by age using native SQL
- GET `/api/v1/users/native/high-spenders?amount=1000` → Find high spending users

What it does:
Executes raw SQL for advanced queries.

### DYNAMIC QUERY (SPECIFICATION API)
- GET `/api/v1/users/search-dynamic?name=raj&status=ACTIVE&age=25` → Dynamic user search

What it does:
Builds queries dynamically using optional filters.

### PROJECTION (INTERFACE)
- GET `/api/v1/users/summary` → Get user summary

What it does:
Fetches only selected fields.

### PROJECTION (DTO)
- GET `/api/v1/users/summary-dto` → Get user summary as DTO

What it does:
Maps results directly into DTO objects.

### AGGREGATION PROJECTION
- GET `/api/v1/users/order-count` → Get user order count

What it does:
Returns aggregated data without loading full entities.

### SUBQUERY
- GET `/api/v1/users/above-average-age` → Users above average age
- GET `/api/v1/users/max-orders` → Users with maximum orders

What it does:
Uses nested queries for advanced filtering.

### EXISTS / NOT EXISTS
- GET `/api/v1/users/with-orders` → Users with orders
- GET `/api/v1/users/without-orders` → Users without orders

What it does:
Checks presence or absence of related records.

### WINDOW FUNCTION
- GET `/api/v1/users/ranking` → User ranking
- GET `/api/v1/users/top-users?limit=3` → Top users

What it does:
Ranks users and retrieves top results using window functions.

### INDEXED QUERY
- GET `/api/v1/users/by-email?email=siraj.chaudhary@gmail.com` → Find user by email

What it does:
Performs fast lookup using indexed column.

### ONE-TO-MANY RELATION
- GET `/api/v1/users/1/orders` → Get user orders

What it does:
Fetches all orders associated with a user.

### SOFT DELETE
- GET `/api/v1/users/all` → Get all users including deleted

What it does:
Retrieves both active and logically deleted users.

## Product APIs

### CRUD
- POST `/api/v1/products` → Create product
- GET `/api/v1/products` → Get all products

What it does:
Handles product creation and retrieval.

### SEARCH
- GET `/api/v1/products/search?keyword=phone` → Search products

### RANGE QUERY
- GET `/api/v1/products/price-range?min=100&max=30000` → Filter products by price range

### PAGINATION AND SORTING
- GET `/api/v1/products/paginated?price=100&page=0&size=5&sort=price,desc` → Get paginated products

### JOIN QUERY
- GET `/api/v1/products/by-category` → Get products by category

### AGGREGATION
- GET `/api/v1/products/by-category?category=Electronics` → Count products by category

### TOP N QUERY
- GET `/api/v1/products/top-expensive?limit=5` → Get top expensive products

### JOIN + GROUP BY
- GET `/api/v1/products/top-selling?limit=5` → Get top selling products

### MANY-TO-MANY RELATION
- GET `/api/v1/products/1/categories` → Get product categories

### ADVANCED SEARCH
- GET `/api/v1/products/search-advanced?keyword=phone&minPrice=1000&maxPrice=200000&category=Electronics&page=0&size=5&sort=price,desc` → Advanced product search

## Order APIs

### CREATE
- POST `/api/v1/orders` → Create order

### BULK INSERT
- POST `/api/v1/orders/bulk` → Create multiple orders

### FILTERING
- GET `/api/v1/orders/by-status?status=COMPLETED` → Filter orders by status

### DATE RANGE
- GET `/api/v1/orders/by-date?start=2025-01-01T00:00:00&end=2030-12-31T23:59:59` → Filter orders by date range

### FETCH JOIN
- GET `/api/v1/orders/with-user?status=COMPLETED` → Get orders with user details

### AGGREGATION
- GET `/api/v1/orders/total-revenue` → Get total revenue
- GET `/api/v1/orders/count-by-status` → Count orders by status

### NATIVE QUERY
- GET `/api/v1/orders/high-value?amount=1000` → Get high value orders
- GET `/api/v1/orders/by-user-name?name=Siraj Chaudhary` → Get orders by user name

### WINDOW FUNCTION
- GET `/api/v1/orders/revenue-trend` → Revenue trend

### MANY-TO-ONE
- GET `/api/v1/orders/1/user` → Get user by order

### PESSIMISTIC LOCK
- POST `/api/v1/orders/1/lock?status=COMPLETED` → Lock order

### OPTIMISTIC LOCK
- POST `/api/v1/orders/1/optimistic-lock?status=CANCELLED` → Update order safely

## Stored Procedure APIs

- GET `/api/v1/sp/user-revenue?userId=1` → Get user total revenue

What it does:
Executes database function to calculate revenue.

---

# Core Query Concepts

### DERIVED QUERY
Queries automatically generated based on method names.  
E.g. `findByName(String name)`

How it works:
- Spring Data JPA parses method names and generates SQL automatically.

Use Case:
- Quick filtering without writing custom queries.

### PAGINATION
Splitting large data into smaller chunks.  
E.g. `page=0&size=5`

Why it matters:
- Reduces memory usage
- Improves API performance
- Essential for large datasets

### SORTING
Ordering results based on fields.  
E.g. `sort=name,asc`

Use Case:
- User listing
- Reports
- Ordered dashboards

### SEARCH (LIKE QUERY)
Partial matching using keywords.  
E.g. `WHERE name LIKE '%keyword%'`

Enhancement:
- Often combined with LOWER() for case-insensitive search.

### JOIN
Combining data from multiple tables.

Types:
- INNER JOIN
- LEFT JOIN

Use Case:
- Fetch related data (User → Orders)

### FETCH JOIN
Used to solve N+1 problem by fetching related data in a single query.

Benefit:
- Reduces multiple DB calls
- Improves performance

### N+1 PROBLEM
One query for parent + N queries for child → performance issue.

Example:
- 1 query → users
- N queries → orders (for each user)

Impact:
- High DB load
- Slow APIs

### AGGREGATION
Using COUNT, SUM, GROUP BY for analytics.

Examples:
- Total revenue
- User count by status

### NATIVE QUERY
Writing raw SQL for complex or optimized queries.

When to use:
- Complex joins
- Database-specific features
- Performance tuning

### SPECIFICATION (DYNAMIC QUERY)
Build queries dynamically at runtime.

Use Case:
- Search APIs with multiple filters
- Optional parameters

### PROJECTION
Fetch only required fields instead of full entity.

Types:
- Interface-based
- DTO-based

Benefit:
- Reduces data transfer
- Improves performance

### SUBQUERY
Query inside another query.

Example:
- Users above average age
- Users with max orders

### EXISTS / NOT EXISTS
Check presence or absence of related data.

Use Case:
- Users with orders
- Users without orders

### WINDOW FUNCTION
Advanced SQL (RANK, running totals, top-N queries).

Examples:
- Ranking users by orders
- Top 5 users
- Running revenue trend

### INDEXED QUERY
Fast lookup using indexed columns.

Example:
- Search by email

Benefit:
- Significant performance improvement

### LOCKING

#### PESSIMISTIC LOCK
Locks row at DB level to prevent concurrent updates.

Behavior:
- Other transactions must wait

Use Case:
- Critical updates (banking, inventory)

#### OPTIMISTIC LOCK
Uses version field to detect conflicts.

Behavior:
- No lock during read
- Fails if data changed before update

Use Case:
- High-read systems
- Scalable applications

---

# How to Run


### Step 1: Clone Project

git clone https://github.com/SirajChaudhary/advanced-query-microservice.git

### Step 2: Create Database
```
CREATE DATABASE advanced_query_db;
```
Run:
- Table scripts (schema.sql)
- Sample data scripts (data.sql)

### Step 3: Configure Application

spring.datasource.url=jdbc:postgresql://localhost:5432/advanced_query_db
spring.datasource.username=your_username
spring.datasource.password=your_password

### Step 4: Run Application
```
mvn spring-boot:run
```
### Step 5: Test APIs

- Import Postman collection
- Run APIs

---

# Key Highlights

- Covers BASIC TO ADVANCED QUERIES
- Demonstrates REAL-WORLD USE CASES
- Includes PERFORMANCE OPTIMIZATION (N+1 FIX)
- Clean layered architecture
- Production-ready patterns

---

# Conclusion

This project demonstrates how to:
- Write efficient and optimized queries
- Handle complex data relationships
- Improve API performance
- Build scalable backend systems

It serves as a complete reference for **Spring Boot + JPA advanced querying**.

---

# License

Free software, by [Siraj Chaudhary](https://www.linkedin.com/in/sirajchaudhary/)