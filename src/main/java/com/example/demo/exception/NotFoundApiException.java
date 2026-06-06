package com.example.demo.exception;

import org.springframework.http.HttpStatus;

public class NotFoundApiException extends ApiException {

    public NotFoundApiException(String error, String message) {
        super(error, message, HttpStatus.NOT_FOUND);
    }
}
