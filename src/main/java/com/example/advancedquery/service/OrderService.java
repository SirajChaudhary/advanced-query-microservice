package com.example.advancedquery.service;

import com.example.advancedquery.dto.OrderRequest;
import com.example.advancedquery.dto.OrderResponse;
import com.example.advancedquery.dto.UserResponse;
import com.example.advancedquery.entity.OrderStatus;
import com.example.advancedquery.projection.RevenueTrendProjection;

import java.time.LocalDateTime;
import java.util.List;

/*
=====================================================
SERVICE: ORDER SERVICE
=====================================================
*/
public interface OrderService {

    OrderResponse createOrder(OrderRequest order);

    List<OrderResponse> createBulkOrders(List<OrderRequest> orders);

    List<OrderResponse> getOrdersByStatus(OrderStatus status);

    List<OrderResponse> getOrdersByDateRange(LocalDateTime start, LocalDateTime end);

    List<OrderResponse> getOrdersWithUser(OrderStatus status);

    Double getTotalRevenue();

    List<Object[]> countOrdersByStatus();

    List<OrderResponse> getHighValueOrders(Double amount);

    List<OrderResponse> getOrdersByUserName(String name);

    List<RevenueTrendProjection> getRevenueTrend();

    UserResponse getUserByOrder(Long orderId);

    void updateOrderWithLock(Long orderId, OrderStatus status);

    void updateOrderOptimistic(Long orderId, OrderStatus status);
}