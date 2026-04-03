package com.example.advancedquery.dto;

import com.example.advancedquery.entity.UserStatus;

/*
=====================================================
DTO: USER RESPONSE
=====================================================
*/
public record UserResponse(
        Long id,
        String name,
        String email,
        Integer age,
        UserStatus status
) {}