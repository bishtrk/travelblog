package com.example.travel.exceptions;

public class NetworkException extends RuntimeException {
    public NetworkException(String msg, Throwable cause) { super(msg, cause); }
}
