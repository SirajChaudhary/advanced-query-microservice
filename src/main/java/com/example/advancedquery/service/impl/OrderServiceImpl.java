package com.example.advancedquery.service.impl;

import com.example.advancedquery.dto.OrderRequest;
import com.example.advancedquery.dto.OrderResponse;
import com.example.advancedquery.dto.UserResponse;
import com.example.advancedquery.entity.Order;
import com.example.advancedquery.entity.OrderStatus;
import com.example.advancedquery.entity.Product;
import com.example.advancedquery.entity.User;
import com.example.advancedquery.exception.ResourceNotFoundException;
import com.example.advancedquery.projection.RevenueTrendProjection;
import com.example.advancedquery.repository.OrderRepository;
import com.example.advancedquery.repository.ProductRepository;
import com.example.advancedquery.repository.UserRepository;
import com.example.advancedquery.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/*
=====================================================
SERVICE IMPLEMENTATION: ORDER SERVICE IMPL
=====================================================

Description:
- Contains business logic for Order operations
- Handles transactions, relationships, and DTO mapping
- Interacts with repository layer

=====================================================
*/
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    // Generate unique business order number
    private String generateOrderNumber() {
        return "ORD-" + System.currentTimeMillis();
    }

    // Mapping: Request DTO → Entity (handles relationships)
    private Order mapToEntity(OrderRequest request) {

        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + request.userId()
                ));

        List<Product> products = request.productIds() != null
                ? productRepository.findAllById(request.productIds())
                : List.of();

        return Order.builder()
                .orderNumber(generateOrderNumber())
                .orderDate(request.orderDate())
                .status(request.status())
                .totalAmount(request.totalAmount())
                .user(user)
                .products(products)
                .build();
    }

    // Mapping: Entity → Response DTO
    private OrderResponse mapToResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getUser() != null ? order.getUser().getId() : null,
                order.getOrderDate(),
                order.getStatus(),
                order.getTotalAmount()
        );
    }

    @Override
    @Transactional
    public OrderResponse createOrder(OrderRequest order) {
        Order saved = orderRepository.save(mapToEntity(order));
        return mapToResponse(saved);
    }

    // Bulk insert within single transaction (rollback on failure)
    @Override
    @Transactional
    public List<OrderResponse> createBulkOrders(List<OrderRequest> orders) {
        List<Order> entities = orders.stream()
                .map(this::mapToEntity)
                .toList();

        return orderRepository.saveAll(entities)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<OrderResponse> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<OrderResponse> getOrdersByDateRange(LocalDateTime start, LocalDateTime end) {
        return orderRepository.findByOrderDateBetween(start, end)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<OrderResponse> getOrdersWithUser(OrderStatus status) {
        return orderRepository.findOrdersWithUser(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public Double getTotalRevenue() {
        return orderRepository.getTotalRevenue();
    }

    @Override
    public List<Object[]> countOrdersByStatus() {
        return orderRepository.countOrdersByStatus();
    }

    @Override
    public List<OrderResponse> getHighValueOrders(Double amount) {
        return orderRepository.findHighValueOrders(amount)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<OrderResponse> getOrdersByUserName(String name) {
        return orderRepository.findOrdersByUserName(name)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<RevenueTrendProjection> getRevenueTrend() {
        return orderRepository.getRevenueTrend();
    }

    @Override
    public UserResponse getUserByOrder(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        User user = order.getUser();

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getAge(),
                user.getStatus()
        );
    }

    // Pessimistic locking (row-level lock)
    @Override
    @Transactional
    public void updateOrderWithLock(Long orderId, OrderStatus status) {

        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        order.setStatus(status);
    }

    // Optimistic locking (version-based concurrency control)
    @Override
    @Transactional
    public void updateOrderOptimistic(Long orderId, OrderStatus status) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        order.setStatus(status);
    }
}