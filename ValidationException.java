package com.healthcare.util;

/** Thrown when input or an action breaks a rule. The message is shown to the user. */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
