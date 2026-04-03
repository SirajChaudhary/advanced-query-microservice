package com.example.advancedquery.service.impl;

import com.example.advancedquery.repository.StoredProcedureRepository;
import com.example.advancedquery.service.StoredProcedureService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/*
=====================================================
SERVICE IMPLEMENTATION: STORED PROCEDURE SERVICE IMPL
=====================================================

Description:
- Handles execution of database stored procedures
- Delegates calls to repository layer

=====================================================
*/
@Service
@RequiredArgsConstructor
public class StoredProcedureServiceImpl implements StoredProcedureService {

    private final StoredProcedureRepository repository;

    @Override
    public BigDecimal getTotalRevenueByUser(Long userId) {

        // Delegates execution to database stored function
        return repository.getTotalRevenueByUser(userId);
    }
}