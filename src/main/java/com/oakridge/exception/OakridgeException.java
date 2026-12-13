package com.oakridge.exception;

public class OakridgeException extends RuntimeException {
    public OakridgeException(String message) {
        super(message);
    }

    public OakridgeException(String message, Throwable cause) {
        super(message, cause);
    }

    public OakridgeException(Throwable cause) {
        super(cause);
    }
}