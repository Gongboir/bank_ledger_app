package com.Bruis3r.banking.exception;

public class TransactionAttributeException extends RuntimeException {
    public TransactionAttributeException(String message) {
        super("Invalid transaction attribute: " + message);
    }
}
