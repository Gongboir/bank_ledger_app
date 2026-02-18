package com.Bruis3r.banking.exception;

public class TransactionAlreadyExistsException extends RuntimeException {
    public TransactionAlreadyExistsException() {
        super("Transaction already exists");
    }
}
