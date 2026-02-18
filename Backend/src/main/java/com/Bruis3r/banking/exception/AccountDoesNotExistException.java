package com.Bruis3r.banking.exception;

public class AccountDoesNotExistException extends RuntimeException {
    public AccountDoesNotExistException(Long id) {
        super("Account not found with ID: " + id);
    }

    public AccountDoesNotExistException(String name) {
        super("Account not found: " + name);
    }
}
