package com.Bruis3r.banking.exception;

public class TransactionDoesNotExistException extends RuntimeException {
    public TransactionDoesNotExistException(Long id) {
        super("Transaction not found with ID: " + id);
    }
}
