package com.example.demo.exception;

import org.springframework.http.HttpStatus;

public class ConflictApiException extends ApiException {

    public ConflictApiException(String error, String message) {
        super(error, message, HttpStatus.CONFLICT);
    }
}
