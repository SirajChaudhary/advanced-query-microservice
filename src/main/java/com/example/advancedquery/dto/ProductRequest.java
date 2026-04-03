package com.example.advancedquery.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

/*
=====================================================
DTO: PRODUCT REQUEST
=====================================================
*/
public record ProductRequest(

        @NotBlank(message = "Product name is required")
        String name,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
        BigDecimal price,

        @NotEmpty(message = "At least one category is required")
        List<Long> categoryIds
) {}