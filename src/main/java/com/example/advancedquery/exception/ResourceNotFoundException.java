package com.example.advancedquery.exception;

/*
=====================================================
EXCEPTION: RESOURCE NOT FOUND
=====================================================

Description:
- Thrown when requested resource is not found
- Typically mapped to HTTP 404

=====================================================
*/
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}