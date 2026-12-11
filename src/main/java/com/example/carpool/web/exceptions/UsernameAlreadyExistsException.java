package com.example.carpool.web.exceptions;

public class UsernameAlreadyExistsException extends RuntimeException {

    public UsernameAlreadyExistsException() {
        super("Потребителското име вече е заето");
    }
}