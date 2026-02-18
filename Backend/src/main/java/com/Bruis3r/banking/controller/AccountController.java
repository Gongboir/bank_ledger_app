package com.Bruis3r.banking.controller;

import com.Bruis3r.banking.dto.*;
import com.Bruis3r.banking.service.BankService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for account operations.
 *
 * Endpoints:
 * - GET /api/accounts - List all accounts
 * - POST /api/accounts - Create account
 * - GET /api/accounts/{id} - Get account by ID
 * - DELETE /api/accounts/{id} - Delete account
 * - GET /api/accounts/{id}/balance - Get account balance
 */
@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final BankService bankService;

    public AccountController(BankService bankService) {
        this.bankService = bankService;
    }

    /**
     * GET /api/accounts
     * Returns all accounts with their balances.
     */
    @GetMapping
    public ResponseEntity<List<AccountDTO>> getAllAccounts() {
        List<AccountDTO> accounts = bankService.getAllAccounts();
        return ResponseEntity.ok(accounts);
    }

    /**
     * POST /api/accounts
     * Creates a new account.
     */
    @PostMapping
    public ResponseEntity<AccountDTO> createAccount(
            @Valid @RequestBody CreateAccountRequest request) {
        AccountDTO account = bankService.createAccount(request.name());
        return ResponseEntity.status(HttpStatus.CREATED).body(account);
    }

    /**
     * GET /api/accounts/{id}
     * Returns account details with balance and transaction count.
     */
    @GetMapping("/{id}")
    public ResponseEntity<AccountDTO> getAccount(@PathVariable Long id) {
        AccountDTO account = bankService.getAccount(id);
        return ResponseEntity.ok(account);
    }

    /**
     * DELETE /api/accounts/{id}
     * Deletes an account and all its transactions.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable Long id) {
        bankService.deleteAccount(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * GET /api/accounts/{id}/balance
     * Returns just the account balance.
     */
    @GetMapping("/{id}/balance")
    public ResponseEntity<BalanceResponse> getBalance(@PathVariable Long id) {
        double balance = bankService.getAccountBalance(id);
        return ResponseEntity.ok(new BalanceResponse(balance));
    }
}