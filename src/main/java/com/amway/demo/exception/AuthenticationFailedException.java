package com.amway.demo.exception;

public class AuthenticationFailedException extends RuntimeException {

    String message = "Authentication Failed.";

    public AuthenticationFailedException() {
        this.message = message;
    }

    public AuthenticationFailedException(String message) {
        this.message = message;
    }

    @Override
    public String getMessage() {

        return message;
    }
}
