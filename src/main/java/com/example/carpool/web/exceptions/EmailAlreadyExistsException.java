package com.example.carpool.web.exceptions;

public class EmailAlreadyExistsException extends RuntimeException {
    public EmailAlreadyExistsException() {
        super("Имейлът вече е регистриран");
    }
}