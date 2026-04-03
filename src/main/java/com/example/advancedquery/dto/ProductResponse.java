package com.example.advancedquery.dto;

import java.math.BigDecimal;
import java.util.List;

/*
=====================================================
DTO: PRODUCT RESPONSE
=====================================================
*/
public record ProductResponse(
        Long id,
        String name,
        BigDecimal price,
        List<String> categories
) {}