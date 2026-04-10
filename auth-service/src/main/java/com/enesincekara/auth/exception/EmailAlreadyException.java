package com.enesincekara.auth.exception;

public class EmailAlreadyException extends RuntimeException {
    public EmailAlreadyException(String message) {
        super(message);
    }
}
