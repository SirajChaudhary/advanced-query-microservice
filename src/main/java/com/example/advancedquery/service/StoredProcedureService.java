package com.example.advancedquery.service;

import java.math.BigDecimal;

/*
=====================================================
SERVICE: STORED PROCEDURE SERVICE
=====================================================
*/
public interface StoredProcedureService {

    BigDecimal getTotalRevenueByUser(Long userId);
}