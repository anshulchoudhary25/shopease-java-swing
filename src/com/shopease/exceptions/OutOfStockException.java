package com.shopease.exceptions;

public class OutOfStockException extends Exception {
    public OutOfStockException(String productName) {
        super("Sorry! '" + productName + "' is out of stock.");
    }
}