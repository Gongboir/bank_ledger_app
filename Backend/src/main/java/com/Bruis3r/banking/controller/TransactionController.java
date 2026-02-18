package com.Bruis3r.banking.controller;

import com.Bruis3r.banking.dto.*;
import com.Bruis3r.banking.service.BankService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for transaction operations.
 *
 * Endpoints:
 * - GET /api/accounts/{id}/transactions - List transactions
 * - POST /api/accounts/{id}/transactions - Add transaction
 * - DELETE /api/accounts/{id}/transactions/{txId} - Remove transaction
 */
@RestController
@RequestMapping("/api/accounts/{accountId}/transactions")
public class TransactionController {

    private final BankService bankService;

    public TransactionController(BankService bankService) {
        this.bankService = bankService;
    }

    /**
     * GET /api/accounts/{accountId}/transactions
     * Returns transactions with optional sorting and filtering.
     *
     * Query parameters:
     * - sort: "amount_asc", "amount_desc" (default: by date desc)
     * - filter: "positive", "negative" (default: all)
     */
    @GetMapping
    public ResponseEntity<List<TransactionDTO>> getTransactions(
            @PathVariable Long accountId,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String filter) {

        List<TransactionDTO> transactions;

        if (filter != null) {
            // Filter by positive/negative
            boolean positive = filter.equalsIgnoreCase("positive");
            transactions = bankService.getTransactionsByType(accountId, positive);
        } else if (sort != null && sort.contains("amount")) {
            // Sort by calculated amount
            boolean ascending = sort.endsWith("asc");
            transactions = bankService.getTransactionsSorted(accountId, ascending);
        } else {
            // Default: all transactions, sorted by date
            transactions = bankService.getTransactions(accountId);
        }

        return ResponseEntity.ok(transactions);
    }

    /**
     * POST /api/accounts/{accountId}/transactions
     * Adds a new transaction to the account.
     * For payments, bank interest rates are automatically applied.
     */
    @PostMapping
    public ResponseEntity<TransactionDTO> addTransaction(
            @PathVariable Long accountId,
            @Valid @RequestBody CreateTransactionRequest request) {
        TransactionDTO transaction = bankService.addTransaction(accountId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }

    /**
     * DELETE /api/accounts/{accountId}/transactions/{transactionId}
     * Removes a transaction from the account.
     */
    @DeleteMapping("/{transactionId}")
    public ResponseEntity<Void> removeTransaction(
            @PathVariable Long accountId,
            @PathVariable Long transactionId) {
        bankService.removeTransaction(accountId, transactionId);
        return ResponseEntity.noContent().build();
    }
}