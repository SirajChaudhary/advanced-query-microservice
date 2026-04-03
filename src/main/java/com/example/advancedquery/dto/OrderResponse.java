package com.example.advancedquery.dto;

import com.example.advancedquery.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/*
=====================================================
DTO: ORDER RESPONSE
=====================================================
*/
public record OrderResponse(
        Long id,
        Long userId,
        LocalDateTime orderDate,
        OrderStatus status,
        BigDecimal totalAmount
) {}