package com.shopease.exceptions;

public class InvalidLoginException extends Exception {
    public InvalidLoginException() {
        super("Invalid username or password!");
    }
}