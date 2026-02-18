package com.Bruis3r.banking.exception;

public class AccountAlreadyExistsException extends RuntimeException {
    public AccountAlreadyExistsException(String name) {
        super("Account already exists: " + name);
    }
}
