package com.example.advancedquery.exception;

import java.time.LocalDateTime;

/*
=====================================================
DTO: API ERROR RESPONSE
=====================================================
*/
public record ApiErrorResponse(

        LocalDateTime timestamp,
        int status,
        String error,
        String path
) {}