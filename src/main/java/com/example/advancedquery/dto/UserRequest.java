package com.example.advancedquery.dto;

import com.example.advancedquery.entity.UserStatus;
import jakarta.validation.constraints.*;

/*
=====================================================
DTO: USER REQUEST
=====================================================
*/
public record UserRequest(

        @NotBlank(message = "Name is required")
        String name,

        @Email(message = "Invalid email")
        @NotBlank(message = "Email is required")
        String email,

        @Min(value = 1, message = "Age must be positive")
        Integer age,

        @NotNull(message = "Status is required")
        UserStatus status
) {}