package com.zeroplate.exception;

public class DuplicateMealException extends RuntimeException {

    public DuplicateMealException(String message) {
        super(message);
    }
}