package com.dearstranger.service.exception;

public class InvalidLetterException extends RuntimeException {
    public InvalidLetterException(String message) {
        super(message);
    }
}
