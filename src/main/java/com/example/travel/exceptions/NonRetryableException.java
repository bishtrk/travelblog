package com.example.travel.exceptions;

public class NonRetryableException extends RuntimeException {
    public NonRetryableException(String msg) { super(msg); }
    public NonRetryableException(String msg, Throwable cause) { super(msg, cause); }
}


