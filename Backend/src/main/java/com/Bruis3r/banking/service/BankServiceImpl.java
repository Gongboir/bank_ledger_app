package com.Bruis3r.banking.service;

import com.Bruis3r.banking.dto.*;
import com.Bruis3r.banking.entity.*;
import com.Bruis3r.banking.exception.*;
import com.Bruis3r.banking.mapper.*;
import com.Bruis3r.banking.repository.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of BankService.
 *
 * Business logic preserved from original PrivateBank.java:
 * - Auto-apply bank interest rates to payments
 * - Balance = sum of all transaction.calculate() values
 * - Sorting and filtering transactions
 */
@Service
@Transactional
public class BankServiceImpl implements BankService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final AuditClient auditClient;

    /**
     * Bank's incoming interest rate (applied to deposits).
     * Preserved from PrivateBank: default 0.05 (5%)
     */
    @Value("${bank.incoming-interest:0.05}")
    private double incomingInterest;

    /**
     * Bank's outgoing interest rate (applied to withdrawals).
     * Preserved from PrivateBank: default 0.10 (10%)
     */
    @Value("${bank.outgoing-interest:0.10}")
    private double outgoingInterest;

    public BankServiceImpl(AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            AuditClient auditClient) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.auditClient = auditClient;
    }

    // ==================== Account Operations ====================

    @Override
    public AccountDTO createAccount(String name) {
        // Check if account exists (from PrivateBank.createAccount)
        if (accountRepository.existsByName(name)) {
            throw new AccountAlreadyExistsException(name);
        }

        Account account = new Account(name);
        account = accountRepository.save(account);

        // Emit audit event
        auditClient.emitAccountCreated(account.getId(), name);

        return AccountMapper.toDTO(account, 0.0);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountDTO getAccount(Long id) {
        Account account = accountRepository.findByIdWithTransactions(id)
                .orElseThrow(() -> new AccountDoesNotExistException(id));
        return AccountMapper.toDTO(account);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountDTO getAccountByName(String name) {
        Account account = accountRepository.findByNameWithTransactions(name)
                .orElseThrow(() -> new AccountDoesNotExistException(name));
        return AccountMapper.toDTO(account);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountDTO> getAllAccounts() {
        return accountRepository.findAll().stream()
                .map(account -> {
                    double balance = getAccountBalanceInternal(account);
                    return AccountMapper.toDTO(account, balance);
                })
                .collect(Collectors.toList());
    }

    @Override
    public void deleteAccount(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountDoesNotExistException(id));

        String accountName = account.getName();
        accountRepository.delete(account);

        // Emit audit event
        auditClient.emitAccountDeleted(id, accountName);
    }

    // ==================== Transaction Operations ====================

    @Override
    public TransactionDTO addTransaction(Long accountId, CreateTransactionRequest request) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountDoesNotExistException(accountId));

        // Create transaction from request
        Transaction transaction = TransactionMapper.fromRequest(request);

        // Apply bank interest rates for payments
        // Preserved from PrivateBank.addTransaction:
        // "need to change the interest rates according to the privatebank"
        if (transaction instanceof Payment payment) {
            payment.setIncomingInterest(this.incomingInterest);
            payment.setOutgoingInterest(this.outgoingInterest);
        }

        // Set account relationship
        transaction.setAccount(account);
        transaction = transactionRepository.save(transaction);

        // Emit audit event
        auditClient.emitTransactionAdded(
                accountId,
                transaction.getId(),
                transaction.calculate());

        return TransactionMapper.toDTO(transaction);
    }

    @Override
    public void removeTransaction(Long accountId, Long transactionId) {
        // Verify account exists
        if (!accountRepository.existsById(accountId)) {
            throw new AccountDoesNotExistException(accountId);
        }

        // Verify transaction exists in account
        if (!transactionRepository.existsByIdAndAccountId(transactionId, accountId)) {
            throw new TransactionDoesNotExistException(transactionId);
        }

        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new TransactionDoesNotExistException(transactionId));

        double amount = transaction.calculate();
        transactionRepository.deleteById(transactionId);

        // Emit audit event
        auditClient.emitTransactionRemoved(accountId, transactionId, amount);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean containsTransaction(Long accountId, Long transactionId) {
        return transactionRepository.existsByIdAndAccountId(transactionId, accountId);
    }

    // ==================== Balance & Queries ====================

    @Override
    @Transactional(readOnly = true)
    public double getAccountBalance(Long accountId) {
        Account account = accountRepository.findByIdWithTransactions(accountId)
                .orElseThrow(() -> new AccountDoesNotExistException(accountId));
        return getAccountBalanceInternal(account);
    }

    /**
     * Internal method to calculate balance.
     * Preserved from PrivateBank.getAccountBalance:
     * Sum of all transaction.calculate() values.
     */
    private double getAccountBalanceInternal(Account account) {
        return account.getTransactions().stream()
                .mapToDouble(Transaction::calculate)
                .sum();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionDTO> getTransactions(Long accountId) {
        if (!accountRepository.existsById(accountId)) {
            throw new AccountDoesNotExistException(accountId);
        }

        return transactionRepository.findByAccountIdOrderByDateDesc(accountId).stream()
                .map(TransactionMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionDTO> getTransactionsSorted(Long accountId, boolean ascending) {
        if (!accountRepository.existsById(accountId)) {
            throw new AccountDoesNotExistException(accountId);
        }

        List<Transaction> transactions = transactionRepository.findByAccountId(accountId);

        // Sort by calculated amount
        // Preserved from PrivateBank.getTransactionsSorted
        Comparator<Transaction> comparator = Comparator.comparingDouble(Transaction::calculate);
        if (!ascending) {
            comparator = comparator.reversed();
        }

        return transactions.stream()
                .sorted(comparator)
                .map(TransactionMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionDTO> getTransactionsByType(Long accountId, boolean positive) {
        if (!accountRepository.existsById(accountId)) {
            throw new AccountDoesNotExistException(accountId);
        }

        // Filter by calculated amount sign
        // Preserved from PrivateBank.getTransactionsByType:
        // "if (positive && t.calculate() > 0 || !positive && t.calculate() < 0)"
        return transactionRepository.findByAccountId(accountId).stream()
                .filter(t -> positive ? t.calculate() > 0 : t.calculate() < 0)
                .map(TransactionMapper::toDTO)
                .collect(Collectors.toList());
    }
}