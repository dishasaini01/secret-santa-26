package com.dearstranger.service.exception;

public class SubmissionsClosedException extends RuntimeException {
    public SubmissionsClosedException(String message) {
        super(message);
    }
}
