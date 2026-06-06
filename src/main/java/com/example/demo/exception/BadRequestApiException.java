package com.example.demo.exception;

import org.springframework.http.HttpStatus;

public class BadRequestApiException extends ApiException {

    public BadRequestApiException(String error, String message) {
        super(error, message, HttpStatus.BAD_REQUEST);
    }
}
