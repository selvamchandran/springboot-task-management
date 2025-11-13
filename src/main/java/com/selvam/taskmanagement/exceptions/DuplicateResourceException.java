package com.selvam.taskmanagement.exceptions;


public class DuplicateResourceException extends RuntimeException{
    public DuplicateResourceException(String message) {
        super(message);
    }
}
