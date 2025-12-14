package com.emsi.service.exception;

public class NoteValidationException extends RuntimeException {
    public NoteValidationException(String message) {
        super(message);
    }
}