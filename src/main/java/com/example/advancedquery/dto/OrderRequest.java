package com.example.advancedquery.dto;

import com.example.advancedquery.entity.OrderStatus;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/*
=====================================================
DTO: ORDER REQUEST
=====================================================
*/
public record OrderRequest(

        @NotNull(message = "User ID is required")
        Long userId,

        @NotNull(message = "Order date is required")
        LocalDateTime orderDate,

        @NotNull(message = "Status is required")
        OrderStatus status,

        @NotNull(message = "Total amount is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Amount must be greater than 0")
        BigDecimal totalAmount,

        List<Long> productIds
) {}