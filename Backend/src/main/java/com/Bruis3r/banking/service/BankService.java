package com.Bruis3r.banking.service;

import com.Bruis3r.banking.dto.*;
import java.util.List;

/**
 * Service interface for banking operations.
 *
 * Adapted from original Bank.java interface.
 */
public interface BankService {

    // ==================== Account Operations ====================

    /**
     * Creates a new account with the given name.
     * 
     * @throws AccountAlreadyExistsException if account name is taken
     */
    AccountDTO createAccount(String name);

    /**
     * Retrieves account by ID.
     * 
     * @throws AccountDoesNotExistException if account not found
     */
    AccountDTO getAccount(Long id);

    /**
     * Retrieves account by name.
     * 
     * @throws AccountDoesNotExistException if account not found
     */
    AccountDTO getAccountByName(String name);

    /**
     * Retrieves all accounts.
     */
    List<AccountDTO> getAllAccounts();

    /**
     * Deletes account by ID.
     * 
     * @throws AccountDoesNotExistException if account not found
     */
    void deleteAccount(Long id);

    // ==================== Transaction Operations ====================

    /**
     * Adds a transaction to an account.
     * For payments, bank interest rates are automatically applied.
     */
    TransactionDTO addTransaction(Long accountId, CreateTransactionRequest request);

    /**
     * Removes a transaction from an account.
     */
    void removeTransaction(Long accountId, Long transactionId);

    /**
     * Checks if a transaction exists in an account.
     */
    boolean containsTransaction(Long accountId, Long transactionId);

    // ==================== Balance & Queries ====================

    /**
     * Calculates the current balance for an account.
     * Sum of all transaction.calculate() values.
     */
    double getAccountBalance(Long accountId);

    /**
     * Retrieves all transactions for an account.
     */
    List<TransactionDTO> getTransactions(Long accountId);

    /**
     * Retrieves transactions sorted by calculated amount.
     * 
     * @param ascending true for ascending, false for descending
     */
    List<TransactionDTO> getTransactionsSorted(Long accountId, boolean ascending);

    /**
     * Retrieves transactions filtered by sign.
     * 
     * @param positive true for positive amounts, false for negative
     */
    List<TransactionDTO> getTransactionsByType(Long accountId, boolean positive);
}
